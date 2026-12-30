package com.gdlr.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.gdlr.Util.IdGenerator;
import com.gdlr.Util.UserUtil;
import com.gdlr.common.api.PageResult;
import com.gdlr.common.exception.BizException;
import com.gdlr.mapper.AdminStatisticsMapper;
import com.gdlr.mapper.BankMapper;
import com.gdlr.mapper.DictMapper;
import com.gdlr.mapper.ExpertMapper;
import com.gdlr.mapper.OperationLogMapper;
import com.gdlr.mapper.UserMapper;
import com.gdlr.model.DTO.AdminBankCreateForm;
import com.gdlr.model.DTO.AdminBankPageForm;
import com.gdlr.model.DTO.AdminBankUpdateForm;
import com.gdlr.model.DTO.AdminExpertCreateForm;
import com.gdlr.model.DTO.AdminExpertUpdateForm;
import com.gdlr.model.DTO.AdminUserPasswordForm;
import com.gdlr.model.DTO.AdminUserStatusForm;
import com.gdlr.model.DTO.AdminUserUpdateForm;
import com.gdlr.model.DTO.DictSaveForm;
import com.gdlr.model.ENUMS.FinanceErrorEnum;
import com.gdlr.model.ENUMS.FinanceStatusEnum;
import com.gdlr.model.ENUMS.ResultCodeEnum;
import com.gdlr.model.ENUMS.RoleEnum;
import com.gdlr.model.ENUMS.StatusEnum;
import com.gdlr.model.ENUMS.UserTypeEnum;
import com.gdlr.model.QUERY.ExpertQuery;
import com.gdlr.model.QUERY.LogQuery;
import com.gdlr.model.QUERY.UserQuery;
import com.gdlr.model.VO.BankVO;
import com.gdlr.model.VO.ExpertVO;
import com.gdlr.model.VO.LogVO;
import com.gdlr.model.VO.StatisticsVO;
import com.gdlr.model.VO.UserVO;
import com.gdlr.model.entity.Bank;
import com.gdlr.model.entity.Dict;
import com.gdlr.model.entity.Expert;
import com.gdlr.model.entity.OperationLog;
import com.gdlr.model.entity.User;
import com.gdlr.security.SecurityUtils;
import com.gdlr.security.TokenRevocationService;
import com.gdlr.service.AdminService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.security.SecureRandom;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * M12 平台管理实现：M12-01 ~ M12-19。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AdminServiceImpl implements AdminService {

    private static final int DEFAULT_PAGE_SIZE = 10;
    private static final int MAX_PAGE_SIZE = 100;
    private static final int STATUS_ENABLED = 1;
    private static final int STATUS_DISABLED = 0;
    private static final String EXPERT_FIELD_TYPE = "EXPERT_FIELD";
    private static final String DEFAULT_SERVICE_MODES = "ONLINE,OFFLINE";

    private static final Pattern PASSWORD_PATTERN = Pattern.compile("^(?=.*[A-Za-z])(?=.*\\d).{8,20}$");
    private static final String PASSWORD_LETTERS = "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnpqrstuvwxyz";
    private static final String PASSWORD_DIGITS = "23456789";
    private static final String PASSWORD_ALL = PASSWORD_LETTERS + PASSWORD_DIGITS + "!@#$%";
    private static final SecureRandom RANDOM = new SecureRandom();

    private final AdminStatisticsMapper adminStatisticsMapper;
    private final UserMapper userMapper;
    private final ExpertMapper expertMapper;
    private final BankMapper bankMapper;
    private final DictMapper dictMapper;
    private final OperationLogMapper operationLogMapper;
    private final PasswordEncoder passwordEncoder;
    private final TokenRevocationService tokenRevocationService;
    private final IdGenerator idGenerator;

    /* ---------------- M12-01 平台概览统计 ---------------- */

    @Override
    public StatisticsVO statistics() {
        LocalDate today = LocalDate.now();
        LocalDateTime todayStart = today.atStartOfDay();
        LocalDateTime monthStart = today.withDayOfMonth(1).atStartOfDay();

        StatisticsVO vo = new StatisticsVO();
        vo.setUserCount(adminStatisticsMapper.countUsers());
        vo.setGoodsCount(adminStatisticsMapper.countGoods());
        vo.setDemandCount(adminStatisticsMapper.countDemands());
        vo.setOrderCount(adminStatisticsMapper.countOrders());
        vo.setFinanceCount(adminStatisticsMapper.countFinances());
        vo.setPendingAuditCount(adminStatisticsMapper.countPendingAudit());
        vo.setTodayOrderCount(adminStatisticsMapper.countOrdersBetween(todayStart, todayStart.plusDays(1)));
        vo.setMonthFinanceAmount(adminStatisticsMapper.sumFinanceBetween(monthStart, monthStart.plusMonths(1)));

        Map<Integer, Integer> counts = new HashMap<>();
        for (Map<String, Object> row : adminStatisticsMapper.financeDistribution()) {
            counts.put(((Number) row.get("status")).intValue(), ((Number) row.get("cnt")).intValue());
        }
        List<StatisticsVO.StatusDistribution> distribution = new ArrayList<>();
        for (FinanceStatusEnum status : FinanceStatusEnum.values()) {
            distribution.add(new StatisticsVO.StatusDistribution(status.getCode(), status.getDesc(),
                    counts.getOrDefault(status.getCode(), 0)));
        }
        vo.setStatusDistribution(distribution);

        LocalDate trendStart = today.minusDays(6);
        Map<String, StatisticsVO.TrendPoint> points = new HashMap<>();
        for (Map<String, Object> row : adminStatisticsMapper.orderTrend(trendStart.atStartOfDay())) {
            String date = String.valueOf(row.get("d"));
            points.computeIfAbsent(date, key -> new StatisticsVO.TrendPoint(key, 0, BigDecimal.ZERO))
                    .setOrderCount(((Number) row.get("cnt")).intValue());
        }
        for (Map<String, Object> row : adminStatisticsMapper.financeTrend(trendStart.atStartOfDay())) {
            String date = String.valueOf(row.get("d"));
            points.computeIfAbsent(date, key -> new StatisticsVO.TrendPoint(key, 0, BigDecimal.ZERO))
                    .setFinanceAmount(toAmount(row.get("amt")));
        }
        List<StatisticsVO.TrendPoint> trend = new ArrayList<>();
        for (int i = 0; i < 7; i++) {
            String date = trendStart.plusDays(i).toString();
            trend.add(points.getOrDefault(date, new StatisticsVO.TrendPoint(date, 0, BigDecimal.ZERO)));
        }
        vo.setTrend(trend);
        return vo;
    }

    /* ---------------- M12-02 后台用户分页 ---------------- */

    @Override
    public PageResult<UserVO> users(UserQuery form) {
        UserQuery query = form == null ? new UserQuery() : form;
        startPage(query.getPageNum(), query.getPageSize());
        List<User> list = userMapper.search(query);
        PageInfo<User> pageInfo = new PageInfo<>(list);
        List<UserVO> vos = pageInfo.getList().stream().map(UserUtil::toUserVO).toList();
        return pageResult(pageInfo, vos);
    }

    /* ---------------- M12-03 后台用户详情 ---------------- */

    @Override
    public UserVO userDetail(String id) {
        return UserUtil.toUserVO(requireUser(id));
    }

    /* ---------------- M12-04 后台用户修改 ---------------- */

    @Override
    public UserVO updateUser(String id, AdminUserUpdateForm form) {
        User user = requireUser(id);
        Long operator = SecurityUtils.currentUserId();
        User update = new User();
        update.setId(user.getId());
        update.setUpdateBy(operator);

        if (StringUtils.hasText(form.getNickname())) {
            update.setNickname(form.getNickname().trim());
        }
        if (StringUtils.hasText(form.getRealName())) {
            update.setRealName(form.getRealName().trim());
        }
        if (StringUtils.hasText(form.getPhone())) {
            String phone = form.getPhone().trim();
            if (!phone.equals(user.getPhone()) && userMapper.countByPhoneExcluding(phone, user.getId()) > 0) {
                throw new BizException(ResultCodeEnum.PHONE_REGISTERED);
            }
            update.setPhone(phone);
        }
        if (StringUtils.hasText(form.getEmail())) {
            update.setEmail(form.getEmail().trim());
        }
        boolean roleChanged = false;
        if (StringUtils.hasText(form.getRole())) {
            String role = requireRole(form.getRole());
            roleChanged = !role.equals(user.getRole());
            update.setRole(role);
        }
        if (StringUtils.hasText(form.getUserType())) {
            update.setUserType(requireUserType(form.getUserType()));
        }

        userMapper.updateByAdmin(update);
        if (roleChanged) {
            // 角色是令牌签发时的快照，变更后旧令牌失效，重新登录即可恢复
            tokenRevocationService.revokeIssuedBefore(user.getId());
        }
        return UserUtil.toUserVO(userMapper.findById(user.getId()));
    }

    /* ---------------- M12-05 启用/禁用用户 ---------------- */

    @Override
    public void updateUserStatus(String id, AdminUserStatusForm form) {
        User user = requireUser(id);
        Long operator = SecurityUtils.currentUserId();
        int status = form.getStatus();
        if (status == STATUS_DISABLED && user.getId().equals(operator)) {
            throw new BizException(ResultCodeEnum.PARAM_INVALID, "不能禁用当前登录账号");
        }
        userMapper.updateStatus(user.getId(), status, trim(form.getRemark()), operator);
        if (status == STATUS_DISABLED) {
            tokenRevocationService.disable(user.getId());
        } else {
            tokenRevocationService.enable(user.getId());
        }
    }

    /* ---------------- M12-06 重置用户密码 ---------------- */

    @Override
    public String resetPassword(String id, AdminUserPasswordForm form) {
        User user = requireUser(id);
        boolean specified = form != null && StringUtils.hasText(form.getNewPassword());
        String raw = specified ? validatePassword(form.getNewPassword()) : randomPassword();
        userMapper.updatePassword(user.getId(), passwordEncoder.encode(raw));
        // 重置后旧令牌立即失效，需使用新密码重新登录
        tokenRevocationService.revokeIssuedBefore(user.getId());
        return specified ? null : raw;
    }

    /* ---------------- M12-07 删除用户 ---------------- */

    @Override
    public void deleteUser(String id) {
        User user = requireUser(id);
        Long operator = SecurityUtils.currentUserId();
        if (user.getId().equals(operator)) {
            throw new BizException(ResultCodeEnum.PARAM_INVALID, "不能删除当前登录账号");
        }
        if (userMapper.countUnfinishedOrders(user.getId()) > 0
                || userMapper.countPendingFinances(user.getId()) > 0) {
            throw new BizException("BA008", "用户存在进行中的业务，无法删除");
        }
        userMapper.logicDelete(user.getId(), operator);
        if (user.getExpertId() != null && user.getExpertId() > 0L) {
            // 专家账号与档案一并删除，避免专家列表残留已删除用户
            expertMapper.logicDelete(user.getExpertId(), operator);
        }
        tokenRevocationService.disable(user.getId());
    }

    /* ---------------- M12-08 专家账号列表 ---------------- */

    @Override
    public PageResult<ExpertVO> experts(ExpertQuery form) {
        ExpertQuery query = form == null ? new ExpertQuery() : form;
        startPage(query.getPageNum(), query.getPageSize());
        List<ExpertVO> list = expertMapper.search(query);
        PageInfo<ExpertVO> pageInfo = new PageInfo<>(list);
        fillServiceModes(pageInfo.getList());
        return pageResult(pageInfo, pageInfo.getList());
    }

    /* ---------------- M12-09 新增专家账号 ---------------- */

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ExpertVO createExpert(AdminExpertCreateForm form) {
        Long operator = SecurityUtils.currentUserId();
        String username = form.getUsername().trim();
        String phone = form.getPhone().trim();
        if (userMapper.countByUsername(username) > 0) {
            throw new BizException(ResultCodeEnum.USERNAME_EXISTS);
        }
        if (userMapper.countByPhone(phone) > 0) {
            throw new BizException(ResultCodeEnum.PHONE_REGISTERED);
        }
        String fieldCode = requireExpertField(form.getFieldCode());
        String rawPassword = StringUtils.hasText(form.getPassword())
                ? validatePassword(form.getPassword())
                : randomPassword();

        User user = new User();
        user.setId(idGenerator.nextId());
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(rawPassword));
        user.setNickname(form.getName().trim());
        user.setPhone(phone);
        user.setRole(RoleEnum.EXPERT.getCode());
        user.setUserType(UserTypeEnum.CONSUMER.getCode());
        user.setStatus(STATUS_ENABLED);
        user.setCreateBy(operator);
        user.setUpdateBy(operator);
        userMapper.insert(user);

        Long expertId = idGenerator.nextId();
        Expert expert = new Expert();
        expert.setId(expertId);
        expert.setUserId(user.getId());
        expert.setName(form.getName().trim());
        expert.setFieldCode(fieldCode);
        expert.setTitle(trim(form.getTitle()));
        expert.setOrganization(trim(form.getOrganization()));
        expert.setIntroduction(trim(form.getIntroduction()));
        expert.setServiceModes(DEFAULT_SERVICE_MODES);
        expert.setRating(new BigDecimal("5.0"));
        expert.setAnsweredCount(0);
        expert.setAppointmentCount(0);
        expert.setStatus(STATUS_ENABLED);
        expert.setCreateBy(operator);
        expert.setUpdateBy(operator);
        expertMapper.insert(expert);

        userMapper.updateExpertId(user.getId(), expertId, operator);
        ExpertVO vo = expertMapper.findVoById(expertId);
        fillServiceModes(List.of(vo));
        return vo;
    }

    /* ---------------- M12-10 修改专家账号 ---------------- */

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ExpertVO updateExpert(String id, AdminExpertUpdateForm form) {
        Expert expert = requireExpert(id);
        Long operator = SecurityUtils.currentUserId();

        Expert update = new Expert();
        update.setId(expert.getId());
        update.setUpdateBy(operator);
        if (form.getStatus() != null) {
            update.setStatus(form.getStatus());
        }
        if (StringUtils.hasText(form.getName())) {
            update.setName(form.getName().trim());
        }
        if (StringUtils.hasText(form.getFieldCode())) {
            update.setFieldCode(requireExpertField(form.getFieldCode()));
        }
        if (StringUtils.hasText(form.getTitle())) {
            update.setTitle(form.getTitle().trim());
        }
        if (StringUtils.hasText(form.getOrganization())) {
            update.setOrganization(form.getOrganization().trim());
        }
        expertMapper.updateByAdmin(update);

        if (form.getStatus() != null && expert.getUserId() != null) {
            userMapper.updateStatus(expert.getUserId(), form.getStatus(), "专家账号状态同步", operator);
            if (form.getStatus() == STATUS_DISABLED) {
                tokenRevocationService.disable(expert.getUserId());
            } else {
                tokenRevocationService.enable(expert.getUserId());
            }
        }
        ExpertVO vo = expertMapper.findVoById(expert.getId());
        fillServiceModes(List.of(vo));
        return vo;
    }

    /* ---------------- M12-11 删除专家账号 ---------------- */

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteExpert(String id) {
        Expert expert = requireExpert(id);
        Long operator = SecurityUtils.currentUserId();
        expertMapper.logicDelete(expert.getId(), operator);
        if (expert.getUserId() != null) {
            userMapper.updateStatus(expert.getUserId(), STATUS_DISABLED, "专家账号已删除", operator);
            userMapper.logicDelete(expert.getUserId(), operator);
            tokenRevocationService.disable(expert.getUserId());
        }
    }

    /* ---------------- M12-16 银行账号列表 ---------------- */

    @Override
    public PageResult<BankVO> banks(AdminBankPageForm form) {
        AdminBankPageForm query = form == null ? new AdminBankPageForm() : form;
        startPage(query.getPageNum(), query.getPageSize());
        List<BankVO> list = bankMapper.page(trim(query.getKeyword()), query.getStatus());
        PageInfo<BankVO> pageInfo = new PageInfo<>(list);
        return pageResult(pageInfo, pageInfo.getList());
    }

    /* ---------------- M12-17 新增银行账号 ---------------- */

    @Override
    @Transactional(rollbackFor = Exception.class)
    public BankVO createBank(AdminBankCreateForm form) {
        Long operator = SecurityUtils.currentUserId();
        String username = form.getUsername().trim();
        String phone = form.getPhone().trim();
        String name = form.getName().trim();
        if (userMapper.countByUsername(username) > 0) {
            throw new BizException(ResultCodeEnum.USERNAME_EXISTS);
        }
        if (userMapper.countByPhone(phone) > 0) {
            throw new BizException(ResultCodeEnum.PHONE_REGISTERED);
        }
        if (bankMapper.countByName(name) > 0) {
            throw new BizException(FinanceErrorEnum.BANK_ACCOUNT_EXISTS.getCode(), "银行名称已存在");
        }
        if (StringUtils.hasText(form.getCreditCode())
                && bankMapper.countByCreditCode(form.getCreditCode().trim()) > 0) {
            throw new BizException(FinanceErrorEnum.BANK_ACCOUNT_EXISTS.getCode(), "统一社会信用代码已存在");
        }
        String rawPassword = StringUtils.hasText(form.getPassword())
                ? validatePassword(form.getPassword())
                : randomPassword();

        Bank bank = new Bank();
        bank.setId(idGenerator.nextId());
        bank.setName(name);
        bank.setCreditCode(trim(form.getCreditCode()));
        bank.setContactName(trim(form.getContactName()));
        bank.setContactPhone(trim(form.getContactPhone()));
        bank.setStatus(STATUS_ENABLED);
        bank.setCreateBy(operator);
        bank.setUpdateBy(operator);
        bankMapper.insert(bank);

        User user = new User();
        user.setId(idGenerator.nextId());
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(rawPassword));
        user.setNickname(StringUtils.hasText(form.getContactName()) ? form.getContactName().trim() : name);
        user.setPhone(phone);
        user.setRole(RoleEnum.BANK.getCode());
        user.setUserType(UserTypeEnum.CONSUMER.getCode());
        user.setStatus(STATUS_ENABLED);
        user.setBankId(bank.getId());
        user.setCreateBy(operator);
        user.setUpdateBy(operator);
        userMapper.insert(user);

        return bankMapper.findVoById(bank.getId());
    }

    /* ---------------- M12-18 修改银行账号 ---------------- */

    @Override
    @Transactional(rollbackFor = Exception.class)
    public BankVO updateBank(String id, AdminBankUpdateForm form) {
        Bank bank = requireBank(id);
        Long operator = SecurityUtils.currentUserId();

        Bank update = new Bank();
        update.setId(bank.getId());
        update.setUpdateBy(operator);
        if (StringUtils.hasText(form.getName())) {
            String name = form.getName().trim();
            if (!name.equals(bank.getName()) && bankMapper.countByName(name) > 0) {
                throw new BizException(FinanceErrorEnum.BANK_ACCOUNT_EXISTS.getCode(), "银行名称已存在");
            }
            update.setName(name);
        }
        if (StringUtils.hasText(form.getContactName())) {
            update.setContactName(form.getContactName().trim());
        }
        if (StringUtils.hasText(form.getContactPhone())) {
            update.setContactPhone(form.getContactPhone().trim());
        }
        if (form.getStatus() != null) {
            update.setStatus(form.getStatus());
        }
        bankMapper.updateByAdmin(update);

        if (form.getStatus() != null) {
            userMapper.updateStatusByBankId(bank.getId(), form.getStatus(), operator);
            List<Long> userIds = userMapper.listIdsByBankId(bank.getId());
            for (Long userId : userIds) {
                if (form.getStatus() == STATUS_DISABLED) {
                    tokenRevocationService.disable(userId);
                } else {
                    tokenRevocationService.enable(userId);
                }
            }
        }
        return bankMapper.findVoById(bank.getId());
    }

    /* ---------------- M12-19 停用/删除银行账号 ---------------- */

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteBank(String id) {
        Bank bank = requireBank(id);
        Long operator = SecurityUtils.currentUserId();
        if (bankMapper.countActiveFinances(bank.getId()) > 0) {
            throw new BizException(FinanceErrorEnum.FINANCE_STATUS_NOT_ALLOWED.getCode(),
                    "存在进行中的融资申请，无法删除");
        }
        List<Long> userIds = userMapper.listIdsByBankId(bank.getId());
        bankMapper.logicDelete(bank.getId(), operator);
        userMapper.logicDeleteByBankId(bank.getId(), operator);
        for (Long userId : userIds) {
            tokenRevocationService.disable(userId);
        }
    }

    /* ---------------- M12-15 字典维护 ---------------- */

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveDict(String type, DictSaveForm form) {
        if (!StringUtils.hasText(type)) {
            throw new BizException(ResultCodeEnum.PARAM_INVALID, "字典类型不能为空");
        }
        String dictType = type.trim();
        Long operator = SecurityUtils.currentUserId();

        Set<String> codes = new HashSet<>();
        for (DictSaveForm.DictItemForm item : form.getItems()) {
            String code = item.getCode().trim();
            if (!codes.add(code)) {
                throw new BizException(ResultCodeEnum.PARAM_INVALID, "字典编码重复：" + code);
            }
        }

        dictMapper.deleteByType(dictType);
        int index = 1;
        for (DictSaveForm.DictItemForm item : form.getItems()) {
            Dict dict = new Dict();
            dict.setId(idGenerator.nextId());
            dict.setDictType(dictType);
            dict.setDictCode(item.getCode().trim());
            dict.setDictName(item.getName().trim());
            dict.setSort(item.getSort() == null ? index : item.getSort());
            dict.setCreateBy(operator);
            dict.setUpdateBy(operator);
            dictMapper.insert(dict);
            index++;
        }
    }

    /* ---------------- M12-14 操作日志 ---------------- */

    @Override
    public PageResult<LogVO> logs(LogQuery form) {
        LogQuery query = form == null ? new LogQuery() : form;
        startPage(query.getPageNum(), query.getPageSize());
        List<OperationLog> list = operationLogMapper.page(query);
        PageInfo<OperationLog> pageInfo = new PageInfo<>(list);
        List<LogVO> vos = pageInfo.getList().stream().map(this::toLogVO).toList();
        return pageResult(pageInfo, vos);
    }

    /* ---------------- 私有辅助 ---------------- */

    private User requireUser(String id) {
        Long userId = parseId(id, "用户 ID");
        User user = userMapper.findById(userId);
        if (user == null) {
            throw new BizException(ResultCodeEnum.NOT_FOUND, "用户不存在");
        }
        return user;
    }

    private Expert requireExpert(String id) {
        Long expertId = parseId(id, "专家 ID");
        Expert expert = expertMapper.findById(expertId);
        if (expert == null) {
            throw new BizException("B5001", "专家不存在");
        }
        return expert;
    }

    private Bank requireBank(String id) {
        Long bankId = parseId(id, "银行 ID");
        Bank bank = bankMapper.findById(bankId);
        if (bank == null) {
            throw new BizException(FinanceErrorEnum.BANK_NOT_FOUND.getCode(),
                    FinanceErrorEnum.BANK_NOT_FOUND.getDesc());
        }
        return bank;
    }

    private String requireRole(String raw) {
        String value = raw.trim();
        for (RoleEnum role : RoleEnum.values()) {
            if (role.getCode().equalsIgnoreCase(value) || role.name().equalsIgnoreCase(value)) {
                return role.getCode();
            }
        }
        throw new BizException(ResultCodeEnum.PARAM_INVALID, "角色码不合法：" + raw);
    }

    private String requireUserType(String raw) {
        String value = raw.trim();
        for (UserTypeEnum type : UserTypeEnum.values()) {
            if (type.getCode().equalsIgnoreCase(value) || type.name().equalsIgnoreCase(value)) {
                return type.getCode();
            }
        }
        throw new BizException(ResultCodeEnum.PARAM_INVALID, "用户类型不合法：" + raw);
    }

    private String requireExpertField(String raw) {
        String code = raw.trim().toUpperCase(Locale.ROOT);
        boolean exists = dictMapper.listByType(EXPERT_FIELD_TYPE).stream()
                .anyMatch(dict -> code.equalsIgnoreCase(dict.getDictCode()));
        if (!exists) {
            throw new BizException(ResultCodeEnum.PARAM_INVALID, "专业领域编码不存在：" + raw);
        }
        return code;
    }

    private String validatePassword(String raw) {
        if (!PASSWORD_PATTERN.matcher(raw).matches()) {
            throw new BizException(ResultCodeEnum.PASSWORD_WEAK,
                    "密码强度不足：8-20 位且包含字母与数字");
        }
        return raw;
    }

    private String randomPassword() {
        StringBuilder builder = new StringBuilder(10);
        builder.append(PASSWORD_LETTERS.charAt(RANDOM.nextInt(PASSWORD_LETTERS.length())));
        builder.append(PASSWORD_DIGITS.charAt(RANDOM.nextInt(PASSWORD_DIGITS.length())));
        for (int i = 2; i < 10; i++) {
            builder.append(PASSWORD_ALL.charAt(RANDOM.nextInt(PASSWORD_ALL.length())));
        }
        return builder.toString();
    }

    private void fillServiceModes(List<ExpertVO> list) {
        if (list == null || list.isEmpty()) {
            return;
        }
        List<Long> ids = list.stream().map(vo -> Long.valueOf(vo.getId())).toList();
        Map<Long, String> modes = new HashMap<>();
        for (Expert expert : expertMapper.listServiceModesByIds(ids)) {
            modes.put(expert.getId(), expert.getServiceModes());
        }
        for (ExpertVO vo : list) {
            String raw = modes.get(Long.valueOf(vo.getId()));
            List<String> values = new ArrayList<>();
            if (StringUtils.hasText(raw)) {
                for (String part : raw.split(",")) {
                    if (StringUtils.hasText(part)) {
                        values.add(part.trim());
                    }
                }
            }
            vo.setServiceModes(values);
        }
    }

    private LogVO toLogVO(OperationLog entry) {
        LogVO vo = new LogVO();
        vo.setId(String.valueOf(entry.getId()));
        vo.setUserId(entry.getUserId() == null ? null : String.valueOf(entry.getUserId()));
        vo.setUserName(entry.getUserName());
        vo.setRole(entry.getRole());
        vo.setOperation(entry.getOperation());
        vo.setMethod(entry.getMethod());
        vo.setPath(entry.getPath());
        vo.setIp(entry.getIp());
        vo.setCostMs(entry.getCostMs());
        vo.setResult(entry.getResult());
        vo.setErrorMsg(entry.getErrorMsg());
        vo.setCreatedAt(entry.getCreateTime() == null ? null
                : entry.getCreateTime().format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        return vo;
    }

    private void startPage(Integer pageNum, Integer pageSize) {
        int num = pageNum == null || pageNum < 1 ? 1 : pageNum;
        int size = pageSize == null || pageSize < 1
                ? DEFAULT_PAGE_SIZE
                : Math.min(pageSize, MAX_PAGE_SIZE);
        PageHelper.startPage(num, size);
    }

    private <T> PageResult<T> pageResult(PageInfo<?> pageInfo, List<T> list) {
        return new PageResult<>(pageInfo.getTotal(), pageInfo.getPageNum(), pageInfo.getPageSize(),
                pageInfo.getPages(), list);
    }

    private BigDecimal toAmount(Object value) {
        if (value == null) {
            return BigDecimal.ZERO;
        }
        return value instanceof BigDecimal decimal ? decimal : new BigDecimal(value.toString());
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
