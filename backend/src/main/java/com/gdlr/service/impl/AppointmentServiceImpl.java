package com.gdlr.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.gdlr.Util.IdGenerator;
import com.gdlr.common.api.PageResult;
import com.gdlr.common.exception.BizException;
import com.gdlr.mapper.AppointmentMapper;
import com.gdlr.mapper.ExpertMapper;
import com.gdlr.mapper.ExpertScheduleMapper;
import com.gdlr.model.DTO.*;
import com.gdlr.model.ENUMS.AppointmentErrorEnum;
import com.gdlr.model.ENUMS.QaErrorEnum;
import com.gdlr.model.ENUMS.ResultCodeEnum;
import com.gdlr.model.QUERY.AppointmentQuery;
import com.gdlr.model.VO.AppointmentVO;
import com.gdlr.model.VO.ScheduleVO;
import com.gdlr.model.entity.Appointment;
import com.gdlr.model.entity.ExpertSchedule;
import com.gdlr.security.LoginUser;
import com.gdlr.security.SecurityUtils;
import com.gdlr.service.AppointmentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;

/**
 * M07 专家预约实现：M07-01 ~ M07-11。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AppointmentServiceImpl implements AppointmentService {

    private static final int STATUS_PENDING = 10;
    private static final int STATUS_CONFIRMED = 20;
    private static final int STATUS_REJECTED = 30;
    private static final int STATUS_COMPLETED = 40;
    private static final int STATUS_CANCELLED = 90;

    private static final int SCHEDULE_DAYS = 14;
    private static final int DEFAULT_PAGE_SIZE = 10;
    private static final int MAX_PAGE_SIZE = 100;

    private static final String ROLE_ADMIN = "ADMIN";
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("H:mm");

    private final AppointmentMapper appointmentMapper;
    private final ExpertScheduleMapper scheduleMapper;
    private final ExpertMapper expertMapper;
    private final IdGenerator idGenerator;

    /* ---------------- M07-01 查询专家可预约时段 ---------------- */

    @Override
    public List<ScheduleVO> availableSchedules(String expertId, String date) {
        Long expert = parseId(expertId, "专家 ID");
        if (expertMapper.countById(expert) == 0) {
            throw new BizException(QaErrorEnum.EXPERT_NOT_FOUND.getCode(),
                    QaErrorEnum.EXPERT_NOT_FOUND.getDesc());
        }
        LocalDate from = LocalDate.now();
        LocalDate to = from.plusDays(SCHEDULE_DAYS);
        if (StringUtils.hasText(date)) {
            parseDate(date);
        }
        return scheduleMapper.listAvailable(expert, from, to, trim(date));
    }

    /* ---------------- M07-10 新增可预约时段 ---------------- */

    @Override
    public ScheduleVO createSchedule(ScheduleCreateForm form) {
        LoginUser user = SecurityUtils.currentUser();
        Long expertId = requireExpertId(user);
        if (expertMapper.countById(expertId) == 0) {
            throw new BizException(QaErrorEnum.EXPERT_NOT_FOUND.getCode(),
                    QaErrorEnum.EXPERT_NOT_FOUND.getDesc());
        }

        LocalDate date = parseDate(form.getDate());
        LocalTime start = parseTime(form.getStartTime());
        LocalTime end = parseTime(form.getEndTime());
        if (!end.isAfter(start)) {
            throw new BizException(ResultCodeEnum.PARAM_INVALID, "结束时间必须晚于开始时间");
        }
        if (LocalDateTime.of(date, start).isBefore(LocalDateTime.now())) {
            throw new BizException(AppointmentErrorEnum.APPOINTMENT_TIME_UNAVAILABLE.getCode(),
                    "预约时间早于当前时间");
        }
        int capacity = form.getCapacity() == null ? 1 : form.getCapacity();
        if (capacity < 1) {
            throw new BizException(ResultCodeEnum.PARAM_INVALID, "可预约人数至少为 1");
        }
        Long userId = Long.valueOf(user.userId());
        // 唯一键 uk_schedule_slot 不含 deleted：删除过的同一开始时间需复用旧行，否则插入冲突
        ExpertSchedule existing = scheduleMapper.findAnyBySlot(expertId, date, start);
        if (existing != null) {
            if (!Integer.valueOf(1).equals(existing.getDeleted())) {
                throw new BizException(AppointmentErrorEnum.APPOINTMENT_TIME_UNAVAILABLE.getCode(),
                        "该时段已存在");
            }
            scheduleMapper.restore(existing.getId(), end, capacity, userId);
            return buildScheduleVO(existing.getId(), expertId, date, start, end, capacity);
        }

        ExpertSchedule schedule = new ExpertSchedule();
        schedule.setId(idGenerator.nextId());
        schedule.setExpertId(expertId);
        schedule.setScheduleDate(date);
        schedule.setStartTime(start);
        schedule.setEndTime(end);
        schedule.setCapacity(capacity);
        schedule.setStatus(1);
        schedule.setCreateBy(userId);
        scheduleMapper.insert(schedule);

        return buildScheduleVO(schedule.getId(), expertId, date, start, end, capacity);
    }

    private ScheduleVO buildScheduleVO(Long id, Long expertId, LocalDate date, LocalTime start,
                                       LocalTime end, int capacity) {
        ScheduleVO vo = new ScheduleVO();
        vo.setId(String.valueOf(id));
        vo.setExpertId(String.valueOf(expertId));
        vo.setDate(date.toString());
        vo.setStartTime(start.format(DateTimeFormatter.ofPattern("HH:mm")));
        vo.setEndTime(end.format(DateTimeFormatter.ofPattern("HH:mm")));
        vo.setCapacity(capacity);
        vo.setBooked(0);
        vo.setStatus(1);
        return vo;
    }

    /* ---------------- M07-11 删除可预约时段 ---------------- */

    @Override
    public void deleteSchedule(String id) {
        Long expertId = requireExpertId(SecurityUtils.currentUser());
        Long scheduleId = parseId(id, "时段 ID");
        ExpertSchedule schedule = scheduleMapper.findById(scheduleId);
        if (schedule == null) {
            return; // 幂等：已删除视为成功
        }
        if (!expertId.equals(schedule.getExpertId())) {
            throw new BizException(AppointmentErrorEnum.APPOINTMENT_TIME_UNAVAILABLE.getCode(),
                    "无权删除该时段");
        }
        if (schedule.getBooked() != null && schedule.getBooked() > 0) {
            throw new BizException(AppointmentErrorEnum.APPOINTMENT_TIME_UNAVAILABLE.getCode(),
                    "该时段已被预约，无法删除");
        }
        if (appointmentMapper.countPendingByScheduleId(scheduleId) > 0) {
            throw new BizException(AppointmentErrorEnum.APPOINTMENT_TIME_UNAVAILABLE.getCode(),
                    "该时段存在待确认预约，无法删除");
        }
        scheduleMapper.softDelete(scheduleId);
    }

    /* ---------------- M07-02 发起预约 ---------------- */

    @Override
    public AppointmentVO createAppointment(AppointmentCreateForm form) {
        Long userId = SecurityUtils.currentUserId();
        Long expertId = parseId(form.getExpertId(), "专家 ID");
        if (expertMapper.countById(expertId) == 0) {
            throw new BizException(QaErrorEnum.EXPERT_NOT_FOUND.getCode(),
                    QaErrorEnum.EXPERT_NOT_FOUND.getDesc());
        }

        ExpertSchedule schedule = requireBookableSchedule(form.getScheduleId(), expertId);

        Appointment appointment = new Appointment();
        appointment.setId(idGenerator.nextId());
        appointment.setExpertId(expertId);
        appointment.setUserId(userId);
        appointment.setScheduleId(schedule.getId());
        appointment.setPhone(form.getPhone().trim());
        appointment.setAppointmentTime(LocalDateTime.of(schedule.getScheduleDate(), schedule.getStartTime()));
        appointment.setDuration(toDurationMinutes(schedule));
        appointment.setTopic(form.getTopic().trim());
        appointment.setDescription(trim(form.getDescription()));
        appointment.setAppointmentStatus(STATUS_PENDING);
        appointment.setCreateBy(userId);
        appointment.setUpdateBy(userId);
        appointmentMapper.insert(appointment);

        return detailVo(appointment.getId());
    }

    /* ---------------- M07-03 我的预约分页 ---------------- */

    @Override
    public PageResult<AppointmentVO> myPage(AppointmentPageForm form) {
        AppointmentPageForm input = form == null ? new AppointmentPageForm() : form;
        AppointmentQuery query = new AppointmentQuery();
        query.setPageNum(input.getPageNum());
        query.setPageSize(input.getPageSize());
        query.setUserId(String.valueOf(SecurityUtils.currentUserId()));
        query.setAppointmentStatus(input.getAppointmentStatus());
        return queryPage(query);
    }

    /* ---------------- M07-04 预约详情 ---------------- */

    @Override
    public AppointmentVO detail(String id) {
        Long appointmentId = parseId(id, "预约 ID");
        Appointment appointment = appointmentMapper.findById(appointmentId);
        if (appointment == null) {
            throw new BizException(AppointmentErrorEnum.APPOINTMENT_NOT_FOUND.getCode(),
                    AppointmentErrorEnum.APPOINTMENT_NOT_FOUND.getDesc());
        }
        requireViewPermission(appointment, SecurityUtils.currentUser());
        return detailVo(appointmentId);
    }

    /* ---------------- M07-05 修改预约 ---------------- */

    @Override
    public AppointmentVO modify(String id, AppointmentModForm form) {
        Long appointmentId = parseId(id, "预约 ID");
        Appointment appointment = appointmentMapper.findById(appointmentId);
        if (appointment == null) {
            throw new BizException(AppointmentErrorEnum.APPOINTMENT_NOT_FOUND.getCode(),
                    AppointmentErrorEnum.APPOINTMENT_NOT_FOUND.getDesc());
        }
        Long userId = SecurityUtils.currentUserId();
        if (!userId.equals(appointment.getUserId())) {
            throw new BizException(AppointmentErrorEnum.APPOINTMENT_NOT_OWNER.getCode(),
                    AppointmentErrorEnum.APPOINTMENT_NOT_OWNER.getDesc());
        }
        if (!Integer.valueOf(STATUS_PENDING).equals(appointment.getAppointmentStatus())) {
            throw new BizException(AppointmentErrorEnum.APPOINTMENT_STATUS_NOT_ALLOWED.getCode(),
                    "已确认的预约需联系专家改期");
        }

        if (StringUtils.hasText(form.getScheduleId())) {
            ExpertSchedule schedule = requireBookableSchedule(form.getScheduleId(), appointment.getExpertId());
            appointment.setScheduleId(schedule.getId());
            appointment.setAppointmentTime(LocalDateTime.of(schedule.getScheduleDate(), schedule.getStartTime()));
            appointment.setDuration(toDurationMinutes(schedule));
        }
        if (StringUtils.hasText(form.getTopic())) {
            String topic = form.getTopic().trim();
            if (topic.length() < 5 || topic.length() > 50) {
                throw new BizException(ResultCodeEnum.PARAM_INVALID, "指导主题长度需为 5-50 字");
            }
            appointment.setTopic(topic);
        }
        if (form.getDescription() != null) {
            String description = form.getDescription();
            if (description.length() > 500) {
                throw new BizException(ResultCodeEnum.PARAM_INVALID, "问题描述最多 500 字");
            }
            appointment.setDescription(description);
        }
        appointment.setUpdateBy(userId);
        appointmentMapper.update(appointment);

        return detailVo(appointmentId);
    }

    /* ---------------- M07-06 取消预约 ---------------- */

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancel(String id, String reason) {
        Long appointmentId = parseId(id, "预约 ID");
        Appointment appointment = appointmentMapper.findById(appointmentId);
        if (appointment == null) {
            throw new BizException(AppointmentErrorEnum.APPOINTMENT_NOT_FOUND.getCode(),
                    AppointmentErrorEnum.APPOINTMENT_NOT_FOUND.getDesc());
        }
        LoginUser user = SecurityUtils.currentUser();
        requireViewPermission(appointment, user);

        Integer status = appointment.getAppointmentStatus();
        if (Integer.valueOf(STATUS_CANCELLED).equals(status)) {
            return; // 幂等
        }
        if (Integer.valueOf(STATUS_REJECTED).equals(status)
                || Integer.valueOf(STATUS_COMPLETED).equals(status)) {
            throw new BizException(AppointmentErrorEnum.APPOINTMENT_STATUS_NOT_ALLOWED.getCode(),
                    AppointmentErrorEnum.APPOINTMENT_STATUS_NOT_ALLOWED.getDesc());
        }
        int affected = appointmentMapper.cancel(appointmentId, trim(reason), Long.valueOf(user.userId()));
        if (affected == 0) {
            Appointment latest = appointmentMapper.findById(appointmentId);
            if (latest != null && Integer.valueOf(STATUS_CANCELLED).equals(latest.getAppointmentStatus())) {
                return; // 并发取消，已由另一请求完成
            }
            throw new BizException(AppointmentErrorEnum.APPOINTMENT_STATUS_NOT_ALLOWED.getCode(),
                    AppointmentErrorEnum.APPOINTMENT_STATUS_NOT_ALLOWED.getDesc());
        }
        if (Integer.valueOf(STATUS_CONFIRMED).equals(status)) {
            scheduleMapper.decrementBooked(appointment.getScheduleId());
        }
    }

    /* ---------------- M07-07 专家预约列表 ---------------- */

    @Override
    public PageResult<AppointmentVO> expertPage(AppointmentPageForm form) {
        AppointmentPageForm input = form == null ? new AppointmentPageForm() : form;
        Long expertId = requireExpertId(SecurityUtils.currentUser());

        AppointmentQuery query = new AppointmentQuery();
        query.setPageNum(input.getPageNum());
        query.setPageSize(input.getPageSize());
        query.setExpertId(String.valueOf(expertId));
        query.setAppointmentStatus(input.getAppointmentStatus());
        return queryPage(query);
    }

    /* ---------------- M07-08 专家处理预约 ---------------- */

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AppointmentVO handle(String id, AppointmentHandleForm form) {
        Long appointmentId = parseId(id, "预约 ID");
        Appointment appointment = appointmentMapper.findById(appointmentId);
        if (appointment == null) {
            throw new BizException(AppointmentErrorEnum.APPOINTMENT_NOT_FOUND.getCode(),
                    AppointmentErrorEnum.APPOINTMENT_NOT_FOUND.getDesc());
        }
        LoginUser user = SecurityUtils.currentUser();
        Long expertId = requireExpertId(user);
        if (!expertId.equals(appointment.getExpertId())) {
            throw new BizException(AppointmentErrorEnum.APPOINTMENT_NOT_OWNER.getCode(),
                    AppointmentErrorEnum.APPOINTMENT_NOT_OWNER.getDesc());
        }

        int target = form.getAppointmentStatus();
        if (target != STATUS_CONFIRMED && target != STATUS_REJECTED) {
            throw new BizException(ResultCodeEnum.PARAM_INVALID, "处理状态仅支持 20 接受、30 拒绝");
        }
        if (Integer.valueOf(target).equals(appointment.getAppointmentStatus())) {
            return detailVo(appointmentId); // 幂等
        }
        if (!Integer.valueOf(STATUS_PENDING).equals(appointment.getAppointmentStatus())) {
            throw new BizException(AppointmentErrorEnum.APPOINTMENT_STATUS_NOT_ALLOWED.getCode(),
                    AppointmentErrorEnum.APPOINTMENT_STATUS_NOT_ALLOWED.getDesc());
        }

        if (target == STATUS_CONFIRMED) {
            int affected = scheduleMapper.incrementBooked(appointment.getScheduleId());
            if (affected == 0) {
                throw new BizException(AppointmentErrorEnum.APPOINTMENT_SLOT_OCCUPIED.getCode(),
                        AppointmentErrorEnum.APPOINTMENT_SLOT_OCCUPIED.getDesc());
            }
        } else if (!StringUtils.hasText(form.getHandleRemark())) {
            throw new BizException(ResultCodeEnum.PARAM_INVALID, "拒绝预约时必须填写处理意见");
        }

        int affected = appointmentMapper.updateHandle(appointmentId, target, STATUS_PENDING,
                trim(form.getHandleRemark()), Long.valueOf(user.userId()));
        if (affected == 0) {
            Appointment latest = appointmentMapper.findById(appointmentId);
            if (latest != null && Integer.valueOf(target).equals(latest.getAppointmentStatus())) {
                return detailVo(appointmentId); // 并发处理，已由另一请求完成
            }
            throw new BizException(AppointmentErrorEnum.APPOINTMENT_STATUS_NOT_ALLOWED.getCode(),
                    AppointmentErrorEnum.APPOINTMENT_STATUS_NOT_ALLOWED.getDesc());
        }
        return detailVo(appointmentId);
    }

    /* ---------------- M07-09 完成预约 ---------------- */

    @Override
    public void complete(String id, AppointmentCompleteForm form) {
        Long appointmentId = parseId(id, "预约 ID");
        Appointment appointment = appointmentMapper.findById(appointmentId);
        if (appointment == null) {
            throw new BizException(AppointmentErrorEnum.APPOINTMENT_NOT_FOUND.getCode(),
                    AppointmentErrorEnum.APPOINTMENT_NOT_FOUND.getDesc());
        }
        LoginUser user = SecurityUtils.currentUser();
        Long expertId = requireExpertId(user);
        if (!expertId.equals(appointment.getExpertId())) {
            throw new BizException(AppointmentErrorEnum.APPOINTMENT_NOT_OWNER.getCode(),
                    AppointmentErrorEnum.APPOINTMENT_NOT_OWNER.getDesc());
        }
        if (Integer.valueOf(STATUS_COMPLETED).equals(appointment.getAppointmentStatus())) {
            return; // 幂等
        }
        if (!Integer.valueOf(STATUS_CONFIRMED).equals(appointment.getAppointmentStatus())) {
            throw new BizException(AppointmentErrorEnum.APPOINTMENT_STATUS_NOT_ALLOWED.getCode(),
                    "仅已确认的预约可标记完成");
        }
        int affected = appointmentMapper.updateComplete(appointmentId, trim(form.getSummary()),
                Long.valueOf(user.userId()));
        if (affected == 0) {
            Appointment latest = appointmentMapper.findById(appointmentId);
            if (latest != null && Integer.valueOf(STATUS_COMPLETED).equals(latest.getAppointmentStatus())) {
                return; // 并发完成
            }
            throw new BizException(AppointmentErrorEnum.APPOINTMENT_STATUS_NOT_ALLOWED.getCode(),
                    "仅已确认的预约可标记完成");
        }
    }
    /* ---------------- 私有辅助 ---------------- */

    private ExpertSchedule requireBookableSchedule(String scheduleId, Long expertId) {
        Long id = parseId(scheduleId, "时段 ID");
        ExpertSchedule schedule = scheduleMapper.findById(id);
        if (schedule == null || !expertId.equals(schedule.getExpertId())) {
            throw new BizException(AppointmentErrorEnum.APPOINTMENT_TIME_UNAVAILABLE.getCode(),
                    "预约时间不在专家可预约时段内");
        }
        if (!Integer.valueOf(1).equals(schedule.getStatus())) {
            throw new BizException(AppointmentErrorEnum.APPOINTMENT_TIME_UNAVAILABLE.getCode(),
                    "该时段已停用");
        }
        int capacity = schedule.getCapacity() == null ? 0 : schedule.getCapacity();
        int booked = schedule.getBooked() == null ? 0 : schedule.getBooked();
        if (booked >= capacity) {
            throw new BizException(AppointmentErrorEnum.APPOINTMENT_SLOT_OCCUPIED.getCode(),
                    AppointmentErrorEnum.APPOINTMENT_SLOT_OCCUPIED.getDesc());
        }
        if (LocalDateTime.of(schedule.getScheduleDate(), schedule.getStartTime()).isBefore(LocalDateTime.now())) {
            throw new BizException(AppointmentErrorEnum.APPOINTMENT_TIME_UNAVAILABLE.getCode(),
                    "预约时间早于当前时间");
        }
        return schedule;
    }

    private int toDurationMinutes(ExpertSchedule schedule) {
        return (int) Duration.between(schedule.getStartTime(), schedule.getEndTime()).toMinutes();
    }

    private void requireViewPermission(Appointment appointment, LoginUser user) {
        boolean admin = user != null && ROLE_ADMIN.equalsIgnoreCase(user.role());
        boolean owner = user != null && String.valueOf(appointment.getUserId()).equals(user.userId());
        boolean expert = user != null && StringUtils.hasText(user.expertId())
                && String.valueOf(appointment.getExpertId()).equals(user.expertId());
        if (!admin && !owner && !expert) {
            throw new BizException(AppointmentErrorEnum.APPOINTMENT_NOT_OWNER.getCode(),
                    AppointmentErrorEnum.APPOINTMENT_NOT_OWNER.getDesc());
        }
    }

    private PageResult<AppointmentVO> queryPage(AppointmentQuery query) {
        int pageNum = query.getPageNum() == null || query.getPageNum() < 1 ? 1 : query.getPageNum();
        int pageSize = query.getPageSize() == null || query.getPageSize() < 1
                ? DEFAULT_PAGE_SIZE
                : Math.min(query.getPageSize(), MAX_PAGE_SIZE);

        PageHelper.startPage(pageNum, pageSize);
        List<AppointmentVO> list = appointmentMapper.search(query);
        PageInfo<AppointmentVO> pageInfo = new PageInfo<>(list);

        return new PageResult<>(pageInfo.getTotal(), pageInfo.getPageNum(), pageInfo.getPageSize(),
                pageInfo.getPages(), pageInfo.getList());
    }

    private AppointmentVO detailVo(Long appointmentId) {
        AppointmentVO vo = appointmentMapper.findVoById(appointmentId);
        if (vo == null) {
            throw new BizException(AppointmentErrorEnum.APPOINTMENT_NOT_FOUND.getCode(),
                    AppointmentErrorEnum.APPOINTMENT_NOT_FOUND.getDesc());
        }
        return vo;
    }

    private Long requireExpertId(LoginUser user) {
        if (user == null || !StringUtils.hasText(user.expertId())) {
            throw new BizException(QaErrorEnum.EXPERT_NOT_FOUND.getCode(),
                    QaErrorEnum.EXPERT_NOT_FOUND.getDesc());
        }
        try {
            return Long.valueOf(user.expertId());
        } catch (NumberFormatException e) {
            throw new BizException(QaErrorEnum.EXPERT_NOT_FOUND.getCode(),
                    QaErrorEnum.EXPERT_NOT_FOUND.getDesc());
        }
    }

    private LocalDate parseDate(String value) {
        try {
            return LocalDate.parse(value.trim(), DateTimeFormatter.ISO_LOCAL_DATE);
        } catch (DateTimeParseException e) {
            throw new BizException(ResultCodeEnum.PARAM_INVALID, "日期格式应为 yyyy-MM-dd");
        }
    }

    private LocalTime parseTime(String value) {
        try {
            return LocalTime.parse(value.trim(), TIME_FORMATTER);
        } catch (DateTimeParseException e) {
            throw new BizException(ResultCodeEnum.PARAM_INVALID, "时间格式应为 HH:mm");
        }
    }

    private Long parseId(String id, String label) {
        if (!StringUtils.hasText(id)) {
            throw new BizException(ResultCodeEnum.PARAM_INVALID, label + "不能为空");
        }
        try {
            return Long.valueOf(id.trim());
        } catch (NumberFormatException e) {
            throw new BizException(ResultCodeEnum.PARAM_INVALID, label + "不合法");
        }
    }

    private String trim(String value) {
        return value == null ? null : value.trim();
    }
}
