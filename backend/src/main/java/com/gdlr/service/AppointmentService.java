package com.gdlr.service;

import com.gdlr.common.api.PageResult;
import com.gdlr.model.DTO.*;
import com.gdlr.model.VO.AppointmentVO;
import com.gdlr.model.VO.ScheduleVO;
import jakarta.validation.Valid;

import java.util.List;

/**
 * M07 专家预约（M07-01 ~ M07-11）。
 */
public interface AppointmentService {

    /* ---------------- 可预约时段 ---------------- */

    List<ScheduleVO> availableSchedules(String expertId, String date);

    ScheduleVO createSchedule(@Valid ScheduleCreateForm form);

    void deleteSchedule(String id);

    /* ---------------- 预约 ---------------- */

    AppointmentVO createAppointment(@Valid AppointmentCreateForm form);

    PageResult<AppointmentVO> myPage(AppointmentPageForm form);

    AppointmentVO detail(String id);

    AppointmentVO modify(String id, AppointmentModForm form);

    void cancel(String id, String reason);

    PageResult<AppointmentVO> expertPage(AppointmentPageForm form);

    AppointmentVO handle(String id, AppointmentHandleForm form);

    void complete(String id, AppointmentCompleteForm form);
}
