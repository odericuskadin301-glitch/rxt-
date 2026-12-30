package com.gdlr.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.gdlr.Util.IdGenerator;
import com.gdlr.common.api.PageResult;
import com.gdlr.common.exception.BizException;
import com.gdlr.mapper.*;
import com.gdlr.model.DTO.*;
import com.gdlr.model.ENUMS.FinanceErrorEnum;
import com.gdlr.model.ENUMS.FinanceStatusEnum;
import com.gdlr.model.ENUMS.NotifyTypeEnum;
import com.gdlr.model.ENUMS.ResultCodeEnum;
import com.gdlr.model.QUERY.FinanceQuery;
import com.gdlr.model.VO.*;
import com.gdlr.model.entity.*;
import com.gdlr.security.LoginUser;
import com.gdlr.security.SecurityUtils;
import com.gdlr.service.FinanceService;
import com.gdlr.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * 融资服务实现：M10 用户端（M10-01 ~ M10-15）与 M11 银行端（M11-01 ~ M11-08）。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class FinanceServiceImpl implements FinanceService {

    private static final int STATUS_DRAFT = 10;
    private static final int STATUS_PENDING = 20;
    private static final int STATUS_SUPPLEMENT = 30;
    private static final int STATUS_APPROVED = 40;
    private static final int STATUS_REJECTED = 50;
    private static final int STATUS_LOAN = 60;
    private static final int STATUS_WITHDRAWN = 90;

    private static final int DEFAULT_PAGE_SIZE = 10;
    private static final int MAX_PAGE_SIZE = 100;
    private static final int DEFAULT_MATCH_LIMIT = 5;
    private static final int MAX_MATCH_LIMIT = 20;

    private static final String ROLE_ADMIN = "ADMIN";
    private static final String MATERIAL_ID_CARD = "ID_CARD";
    private static final Set<String> MATERIAL_TYPES = Set.of(
            "ID_CARD", "LAND_CONTRACT", "INCOME_PROOF", "BANK_FLOW", "OTHER");

    private static final TypeReference<List<String>> STRING_LIST_TYPE = new TypeReference<>() {
    };

    private final BankMapper bankMapper;
    private final FinanceProductMapper productMapper;
    private final FinanceApplyMapper applyMapper;
    private final FinanceMaterialMapper materialMapper;
    private final FinanceProgressMapper progressMapper;
    private final FileInfoMapper fileInfoMapper;
    private final UserMapper userMapper;
    private final IdGenerator idGenerator;
    private final ObjectMapper objectMapper;
    private final NotificationService notificationService;

    /* ---------------- M10-01 银行列表 ---------------- */

    @Override
    public List<BankVO> banks(String keyword) {
        return bankMapper.list(trim(keyword));
    }

    /* ---------------- M10-02 银行详情 ---------------- */

    @Override
    public BankVO bankDetail(String id) {
        Long bankId = parseId(id, "银行 ID");
        Bank bank = bankMapper.findById(bankId);
        if (bank == null || !Integer.valueOf(1).equals(bank.getStatus())) {
            throw new BizException(FinanceErrorEnum.BANK_NOT_FOUND.getCode(),
                    FinanceErrorEnum.BANK_NOT_FOUND.getDesc());
        }
        return bankMapper.findVoById(bankId);
    }

    /* ---------------- M10-03 银行融资产品列表 ---------------- */

    @Override
    public List<FinanceProductVO> bankProducts(String id) {
        Long bankId = parseId(id, "银行 ID");
        if (bankMapper.findById(bankId) == null) {
            throw new BizException(FinanceErrorEnum.BANK_NOT_FOUND.getCode(),
                    FinanceErrorEnum.BANK_NOT_FOUND.getDesc());
        }
        return productMapper.listByBankId(bankId).stream().map(this::toProductVO).toList();
    }

    /* ---------------- M10-04 提交融资申请 ---------------- */

    @Override
    @Transactional(rollbackFor = Exception.class)
    public FinanceVO create(FinanceCreateForm form) {
        Long userId = SecurityUtils.currentUserId();
        Long bankId = parseId(form.getBankId(), "受理银行 ID");
        Bank bank = bankMapper.findById(bankId);
        if (bank == null || !Integer.valueOf(1).equals(bank.getStatus())) {
            throw new BizException(FinanceErrorEnum.BANK_NOT_FOUND.getCode(),
                    FinanceErrorEnum.BANK_NOT_FOUND.getDesc());
        }

        FinanceProduct product = resolveProduct(form.getProductId(), bankId);
        validateAmountTerm(form.getAmount(), form.getTerm(), product);

        boolean submit = form.getSubmit() == null || form.getSubmit();
        Long financeId = idGenerator.nextId();
        FinanceApply apply = new FinanceApply();
        apply.setId(financeId);
        apply.setFinanceNo(generateFinanceNo(financeId));
        apply.setApplicantId(userId);
        apply.setBankId(bankId);
        apply.setProductId(product == null ? null : product.getId());
        apply.setAmount(form.getAmount());
        apply.setTerm(form.getTerm());
        apply.setPurpose(form.getPurpose());
        apply.setFinanceStatus(submit ? STATUS_PENDING : STATUS_DRAFT);
        apply.setSubmittedAt(submit ? LocalDateTime.now() : null);
        apply.setCreateBy(userId);
        apply.setUpdateBy(userId);
        applyMapper.insert(apply);

        saveMaterials(financeId, form.getMaterialFileIds(), userId, false);

        if (submit) {
            requireMaterials(financeId, product);
            addProgress(financeId, STATUS_DRAFT, STATUS_PENDING, "提交融资申请", SecurityUtils.currentUser());
        }
        return detailVo(financeId);
    }

    /* ---------------- M10-05 我的融资列表 ---------------- */

    @Override
    public PageResult<FinanceVO> myPage(FinancePageForm form) {
        FinancePageForm input = form == null ? new FinancePageForm() : form;
        FinanceQuery query = new FinanceQuery();
        query.setPageNum(input.getPageNum());
        query.setPageSize(input.getPageSize());
        query.setApplicantId(String.valueOf(SecurityUtils.currentUserId()));
        query.setFinanceStatus(input.getFinanceStatus());
        return queryPage(query);
    }

    /* ---------------- M10-06 融资申请详情 ---------------- */

    @Override
    public FinanceVO detail(String id) {
        Long financeId = parseId(id, "融资 ID");
        FinanceApply apply = requireApply(financeId);
        requireViewPermission(apply, SecurityUtils.currentUser());
        return detailVo(financeId);
    }

    /* ---------------- M10-07 修改融资申请 ---------------- */

    @Override
    @Transactional(rollbackFor = Exception.class)
    public FinanceVO modify(String id, FinanceModForm form) {
        Long financeId = parseId(id, "融资 ID");
        FinanceApply apply = requireApply(financeId);
        LoginUser user = SecurityUtils.currentUser();
        if (!String.valueOf(apply.getApplicantId()).equals(user.userId())) {
            throw new BizException(FinanceErrorEnum.FINANCE_NOT_OWNER.getCode(),
                    FinanceErrorEnum.FINANCE_NOT_OWNER.getDesc());
        }
        if (!Integer.valueOf(STATUS_DRAFT).equals(apply.getFinanceStatus())
                && !Integer.valueOf(STATUS_SUPPLEMENT).equals(apply.getFinanceStatus())) {
            throw new BizException(FinanceErrorEnum.FINANCE_STATUS_NOT_ALLOWED.getCode(),
                    FinanceErrorEnum.FINANCE_STATUS_NOT_ALLOWED.getDesc());
        }

        FinanceProduct product = apply.getProductId() == null ? null : productMapper.findById(apply.getProductId());
        BigDecimal amount = form.getAmount() == null ? apply.getAmount() : form.getAmount();
        Integer term = form.getTerm() == null ? apply.getTerm() : form.getTerm();
        validateAmountTerm(amount, term, product);

        if (form.getAmount() != null) {
            apply.setAmount(form.getAmount());
        }
        if (form.getTerm() != null) {
            apply.setTerm(form.getTerm());
        }
        if (StringUtils.hasText(form.getPurpose())) {
            String purpose = form.getPurpose();
            if (purpose.length() < 10 || purpose.length() > 500) {
                throw new BizException(ResultCodeEnum.PARAM_INVALID, "资金用途长度需为 10-500 字");
            }
            apply.setPurpose(purpose);
        }
        if (form.getMaterialFileIds() != null) {
            saveMaterials(financeId, form.getMaterialFileIds(), Long.valueOf(user.userId()), true);
        }

        boolean submit = Boolean.TRUE.equals(form.getSubmit());
        int fromStatus = apply.getFinanceStatus();
        if (submit) {
            requireMaterials(financeId, product);
            apply.setFinanceStatus(STATUS_PENDING);
            apply.setSubmittedAt(LocalDateTime.now());
        }
        apply.setUpdateBy(Long.valueOf(user.userId()));
        applyMapper.update(apply);

        if (submit) {
            addProgress(financeId, fromStatus, STATUS_PENDING, "修改并重新提交", user);
        }
        return detailVo(financeId);
    }

    /* ---------------- M10-08 撤回/删除融资申请 ---------------- */

    @Override
    public void withdraw(String id, String reason) {
        Long financeId = parseId(id, "融资 ID");
        FinanceApply apply = requireApply(financeId);
        LoginUser user = SecurityUtils.currentUser();
        if (!String.valueOf(apply.getApplicantId()).equals(user.userId())) {
            throw new BizException(FinanceErrorEnum.FINANCE_NOT_OWNER.getCode(),
                    FinanceErrorEnum.FINANCE_NOT_OWNER.getDesc());
        }
        if (Integer.valueOf(STATUS_WITHDRAWN).equals(apply.getFinanceStatus())) {
            return; // 幂等
        }
        if (Integer.valueOf(STATUS_DRAFT).equals(apply.getFinanceStatus())) {
            applyMapper.logicDelete(financeId);
            return;
        }
        if (!Integer.valueOf(STATUS_PENDING).equals(apply.getFinanceStatus())) {
            throw new BizException(FinanceErrorEnum.FINANCE_STATUS_NOT_ALLOWED.getCode(),
                    FinanceErrorEnum.FINANCE_STATUS_NOT_ALLOWED.getDesc());
        }
        apply.setFinanceStatus(STATUS_WITHDRAWN);
        apply.setAuditRemark(trim(reason));
        apply.setUpdateBy(Long.valueOf(user.userId()));
        applyMapper.update(apply);
        addProgress(financeId, STATUS_PENDING, STATUS_WITHDRAWN, trim(reason), user);
    }

    /* ---------------- M10-09 按用户查询融资信息 ---------------- */

    @Override
    public PageResult<FinanceVO> byUser(String userId, FinancePageForm form) {
        Long targetUserId = parseId(userId, "用户 ID");
        LoginUser user = SecurityUtils.currentUser();
        boolean admin = ROLE_ADMIN.equalsIgnoreCase(user.role());
        if (!admin && !targetUserId.equals(Long.valueOf(user.userId()))) {
            throw new BizException(ResultCodeEnum.FORBIDDEN_DATA, "仅可查询本人融资信息");
        }
        FinancePageForm input = form == null ? new FinancePageForm() : form;
        FinanceQuery query = new FinanceQuery();
        query.setPageNum(input.getPageNum());
        query.setPageSize(input.getPageSize());
        query.setApplicantId(String.valueOf(targetUserId));
        query.setFinanceStatus(input.getFinanceStatus());
        return queryPage(query);
    }

    /* ---------------- M10-10 上传融资材料 ---------------- */

    @Override
    @Transactional(rollbackFor = Exception.class)
    public FinanceMaterialVO uploadMaterial(String id, FinanceMaterialUploadForm form) {
        Long financeId = parseId(id, "融资 ID");
        FinanceApply apply = requireApply(financeId);
        Long userId = SecurityUtils.currentUserId();
        if (!userId.equals(apply.getApplicantId())) {
            throw new BizException(FinanceErrorEnum.FINANCE_NOT_OWNER.getCode(),
                    FinanceErrorEnum.FINANCE_NOT_OWNER.getDesc());
        }
        if (!Integer.valueOf(STATUS_DRAFT).equals(apply.getFinanceStatus())
                && !Integer.valueOf(STATUS_SUPPLEMENT).equals(apply.getFinanceStatus())) {
            throw new BizException(FinanceErrorEnum.FINANCE_STATUS_NOT_ALLOWED.getCode(),
                    "已提交审核的材料不可再上传");
        }
        String materialType = requireMaterialType(form.getMaterialType());
        FileInfo file = requireFile(form.getFileId());

        materialMapper.logicDeleteByType(financeId, materialType);
        FinanceMaterial material = insertMaterial(financeId, materialType, file, userId);

        FinanceMaterialVO vo = new FinanceMaterialVO();
        vo.setId(String.valueOf(material.getId()));
        vo.setFinanceId(String.valueOf(financeId));
        vo.setMaterialType(materialType);
        vo.setFileId(String.valueOf(file.getId()));
        vo.setFileName(file.getFileName());
        vo.setUrl(file.getUrl());
        vo.setUploadedAt(java.time.LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        return vo;
    }

    /* ---------------- M10-11 融资材料列表 ---------------- */

    @Override
    public List<FinanceMaterialVO> materials(String id) {
        Long financeId = parseId(id, "融资 ID");
        FinanceApply apply = requireApply(financeId);
        requireViewPermission(apply, SecurityUtils.currentUser());
        return materialMapper.listByFinanceId(financeId);
    }

    /* ---------------- M10-12 删除融资材料 ---------------- */

    @Override
    public void deleteMaterial(String id, String materialId) {
        Long financeId = parseId(id, "融资 ID");
        FinanceApply apply = requireApply(financeId);
        Long userId = SecurityUtils.currentUserId();
        if (!userId.equals(apply.getApplicantId())) {
            throw new BizException(FinanceErrorEnum.FINANCE_NOT_OWNER.getCode(),
                    FinanceErrorEnum.FINANCE_NOT_OWNER.getDesc());
        }
        if (!Integer.valueOf(STATUS_DRAFT).equals(apply.getFinanceStatus())
                && !Integer.valueOf(STATUS_SUPPLEMENT).equals(apply.getFinanceStatus())) {
            throw new BizException(FinanceErrorEnum.FINANCE_STATUS_NOT_ALLOWED.getCode(),
                    "已提交审核的材料不可删除");
        }
        FinanceMaterial material = materialMapper.findById(parseId(materialId, "材料 ID"));
        if (material == null || !financeId.equals(material.getFinanceId())) {
            throw new BizException(ResultCodeEnum.NOT_FOUND, "材料不存在");
        }
        materialMapper.logicDelete(material.getId());
    }

    /* ---------------- M10-13 融资审核进度 ---------------- */

    @Override
    public List<FinanceProgressVO> progress(String id) {
        Long financeId = parseId(id, "融资 ID");
        FinanceApply apply = requireApply(financeId);
        requireViewPermission(apply, SecurityUtils.currentUser());
        return progressMapper.listByFinanceId(financeId);
    }

    /* ---------------- M10-14 农户融资智能匹配 ---------------- */

    @Override
    public List<MatchVO> match(String financeId, Integer limit) {
        Long userId = SecurityUtils.currentUserId();
        FinanceApply base;
        if (StringUtils.hasText(financeId)) {
            base = requireApply(parseId(financeId, "融资 ID"));
            if (!userId.equals(base.getApplicantId())) {
                throw new BizException(FinanceErrorEnum.FINANCE_NOT_OWNER.getCode(),
                        FinanceErrorEnum.FINANCE_NOT_OWNER.getDesc());
            }
        } else {
            base = applyMapper.findLatestByApplicant(userId);
            if (base == null) {
                throw new BizException(FinanceErrorEnum.NO_MATCH_RESULT.getCode(),
                        FinanceErrorEnum.NO_MATCH_RESULT.getDesc());
            }
        }

        int size = limit == null || limit < 1 ? DEFAULT_MATCH_LIMIT : Math.min(limit, MAX_MATCH_LIMIT);
        List<FinanceVO> candidates = applyMapper.listMatchCandidates(userId, base.getId());
        if (candidates.isEmpty()) {
            return List.of();
        }

        List<MatchVO> results = new ArrayList<>();
        for (FinanceVO candidate : candidates) {
            results.add(score(base, candidate));
        }
        results.sort(Comparator.comparing(MatchVO::getMatchScore).reversed());
        return results.size() > size ? results.subList(0, size) : results;
    }

    /* ---------------- M10-15 我的融资状态数量 ---------------- */

    @Override
    public FinanceCountVO myCount() {
        List<Map<String, Object>> rows = applyMapper.countByApplicant(SecurityUtils.currentUserId());
        FinanceCountVO vo = new FinanceCountVO();
        vo.setDraft(0);
        vo.setPending(0);
        vo.setSupplement(0);
        vo.setApproved(0);
        vo.setRejected(0);
        vo.setLoaned(0);
        vo.setWithdrawn(0);
        for (Map<String, Object> row : rows) {
            int status = ((Number) row.get("status")).intValue();
            int count = ((Number) row.get("cnt")).intValue();
            switch (status) {
                case STATUS_DRAFT -> vo.setDraft(count);
                case STATUS_PENDING -> vo.setPending(count);
                case STATUS_SUPPLEMENT -> vo.setSupplement(count);
                case STATUS_APPROVED -> vo.setApproved(count);
                case STATUS_REJECTED -> vo.setRejected(count);
                case STATUS_LOAN -> vo.setLoaned(count);
                case STATUS_WITHDRAWN -> vo.setWithdrawn(count);
                default -> log.debug("忽略未知融资状态: {}", status);
            }
        }
        return vo;
    }

    /* ---------------- M11-01 银行工作台统计 ---------------- */

    @Override
    public StatisticsVO bankStatistics() {
        Long bankId = requireBankId(SecurityUtils.currentUser());

        Map<Integer, Integer> counts = new HashMap<>();
        int total = 0;
        for (Map<String, Object> row : applyMapper.countByBank(bankId)) {
            int status = ((Number) row.get("status")).intValue();
            int count = ((Number) row.get("cnt")).intValue();
            counts.put(status, count);
            total += count;
        }

        LocalDate today = LocalDate.now();
        LocalDateTime monthStart = today.withDayOfMonth(1).atStartOfDay();

        StatisticsVO vo = new StatisticsVO();
        vo.setFinanceCount(total);
        vo.setPendingFinanceCount(counts.getOrDefault(STATUS_PENDING, 0));
        vo.setMonthFinanceAmount(applyMapper.sumAmountByBank(bankId, monthStart, monthStart.plusMonths(1)));

        List<StatisticsVO.StatusDistribution> distribution = new ArrayList<>();
        for (FinanceStatusEnum status : FinanceStatusEnum.values()) {
            distribution.add(new StatisticsVO.StatusDistribution(status.getCode(), status.getDesc(),
                    counts.getOrDefault(status.getCode(), 0)));
        }
        vo.setStatusDistribution(distribution);

        LocalDate trendStart = today.minusDays(6);
        Map<String, StatisticsVO.TrendPoint> points = new HashMap<>();
        for (Map<String, Object> row : applyMapper.trendByBank(bankId, trendStart.atStartOfDay())) {
            String date = String.valueOf(row.get("d"));
            points.put(date, new StatisticsVO.TrendPoint(date, null, toAmount(row.get("amt"))));
        }
        List<StatisticsVO.TrendPoint> trend = new ArrayList<>();
        for (int i = 0; i < 7; i++) {
            String date = trendStart.plusDays(i).toString();
            trend.add(points.getOrDefault(date, new StatisticsVO.TrendPoint(date, null, BigDecimal.ZERO)));
        }
        vo.setTrend(trend);
        return vo;
    }

    /* ---------------- M11-02 银行端融资申请列表 ---------------- */

    @Override
    public PageResult<FinanceVO> bankPage(BankFinancePageForm form) {
        Long bankId = requireBankId(SecurityUtils.currentUser());
        BankFinancePageForm input = form == null ? new BankFinancePageForm() : form;
        FinanceQuery query = new FinanceQuery();
        query.setPageNum(input.getPageNum());
        query.setPageSize(input.getPageSize());
        query.setBankId(String.valueOf(bankId));
        query.setKeyword(trim(input.getKeyword()));
        query.setFinanceStatus(input.getFinanceStatus());
        query.setMinAmount(input.getMinAmount());
        query.setMaxAmount(input.getMaxAmount());
        return queryPage(query);
    }

    /* ---------------- M11-03 银行端融资申请详情 ---------------- */

    @Override
    public FinanceVO bankFinanceDetail(String id) {
        Long financeId = parseId(id, "融资 ID");
        FinanceApply apply = requireApply(financeId);
        requireBankAccess(apply, SecurityUtils.currentUser());
        return detailVo(financeId);
    }

    /* ---------------- M11-04 融资审核 ---------------- */

    @Override
    @Transactional(rollbackFor = Exception.class)
    public FinanceVO review(String id, FinanceReviewForm form) {
        Long financeId = parseId(id, "融资 ID");
        FinanceApply apply = requireApply(financeId);
        LoginUser user = SecurityUtils.currentUser();
        requireBankAccess(apply, user);

        String action = form.getResult().trim().toUpperCase(Locale.ROOT);
        Integer target;
        switch (action) {
            case "APPROVE" -> target = STATUS_APPROVED;
            case "REJECT" -> target = STATUS_REJECTED;
            case "SUPPLEMENT" -> target = STATUS_SUPPLEMENT;
            case "LOAN" -> target = STATUS_LOAN;
            default -> throw new BizException(ResultCodeEnum.PARAM_INVALID, "审核动作不合法：" + form.getResult());
        }

        int fromStatus = apply.getFinanceStatus();
        if (target.intValue() == fromStatus) {
            // 幂等：重复提交同一审核结果不报错，也不重复写进度
            return detailVo(financeId);
        }

        String remark = trim(form.getAuditRemark());
        boolean needRemark = target.intValue() == STATUS_REJECTED || target.intValue() == STATUS_SUPPLEMENT;
        if (needRemark && !StringUtils.hasText(remark)) {
            throw new BizException(FinanceErrorEnum.AUDIT_OPINION_REQUIRED.getCode(),
                    FinanceErrorEnum.AUDIT_OPINION_REQUIRED.getDesc());
        }

        boolean allowed = fromStatus == STATUS_PENDING
                ? target.intValue() == STATUS_APPROVED || target.intValue() == STATUS_REJECTED
                    || target.intValue() == STATUS_SUPPLEMENT
                : fromStatus == STATUS_APPROVED && target.intValue() == STATUS_LOAN;
        if (!allowed) {
            throw new BizException(FinanceErrorEnum.FINANCE_STATUS_NOT_ALLOWED.getCode(),
                    FinanceErrorEnum.FINANCE_STATUS_NOT_ALLOWED.getDesc());
        }

        BigDecimal approvedAmount = null;
        Integer approvedTerm = null;
        if (target.intValue() == STATUS_APPROVED) {
            approvedAmount = form.getApprovedAmount() == null ? apply.getAmount() : form.getApprovedAmount();
            approvedTerm = form.getApprovedTerm() == null ? apply.getTerm() : form.getApprovedTerm();
            if (approvedAmount == null || approvedAmount.compareTo(BigDecimal.ZERO) <= 0
                    || approvedAmount.compareTo(apply.getAmount()) > 0) {
                throw new BizException(ResultCodeEnum.PARAM_INVALID, "批准金额需大于 0 且不超过申请金额");
            }
            if (approvedTerm == null || approvedTerm < 1 || approvedTerm > 120) {
                throw new BizException(ResultCodeEnum.PARAM_INVALID, "批准期限需为 1-120 个月");
            }
        } else if (target.intValue() == STATUS_LOAN) {
            approvedAmount = apply.getApprovedAmount();
            approvedTerm = apply.getApprovedTerm();
        }

        int affected = applyMapper.updateReview(financeId, fromStatus, target, remark, approvedAmount, approvedTerm,
                Long.valueOf(user.userId()));
        if (affected == 0) {
            FinanceApply latest = requireApply(financeId);
            if (latest.getFinanceStatus() != null && latest.getFinanceStatus().equals(target)) {
                return detailVo(financeId); // 并发提交同一结果
            }
            throw new BizException(ResultCodeEnum.CONFLICT, "融资状态已被其他操作变更，请刷新后重试");
        }
        addProgress(financeId, fromStatus, target, reviewOpinion(action, remark), user);
        notifyApplicant(apply, target, remark);
        return detailVo(financeId);
    }

    /* ---------------- M11-05 银行端删除融资信息 ---------------- */

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void bankDelete(String id, String reason) {
        Long financeId = parseId(id, "融资 ID");
        FinanceApply apply = requireApply(financeId);
        LoginUser user = SecurityUtils.currentUser();
        requireBankAccess(apply, user);
        if (Integer.valueOf(STATUS_LOAN).equals(apply.getFinanceStatus())) {
            throw new BizException(FinanceErrorEnum.FINANCE_STATUS_NOT_ALLOWED.getCode(),
                    "已放款的融资记录不可删除");
        }
        applyMapper.logicDeleteWithReason(financeId, trim(reason), Long.valueOf(user.userId()));
    }

    /* ---------------- M11-06 银行端智能匹配 ---------------- */

    @Override
    public List<MatchVO> bankMatch(String productId, Integer limit) {
        Long bankId = requireBankId(SecurityUtils.currentUser());
        List<FinanceProduct> products = productMapper.listByBankId(bankId);

        FinanceProduct fixed = null;
        if (StringUtils.hasText(productId)) {
            fixed = productMapper.findById(parseId(productId, "融资产品 ID"));
            if (fixed == null || !bankId.equals(fixed.getBankId())
                    || !Integer.valueOf(1).equals(fixed.getStatus())) {
                throw new BizException(ResultCodeEnum.PARAM_INVALID, "融资产品不存在或已下架");
            }
        }

        int size = limit == null || limit < 1 ? DEFAULT_MATCH_LIMIT : Math.min(limit, MAX_MATCH_LIMIT);
        List<FinanceVO> candidates = applyMapper.listBankCandidates(bankId,
                fixed == null ? null : fixed.getId());
        if (candidates.isEmpty()) {
            return List.of();
        }

        List<Long> applicantIds = candidates.stream()
                .map(vo -> parseId(vo.getApplicantId(), "申请人 ID"))
                .distinct()
                .toList();
        Map<Long, Integer> history = new HashMap<>();
        for (Map<String, Object> row : applyMapper.countApprovedGroupByApplicant(bankId, applicantIds)) {
            history.put(((Number) row.get("applicantId")).longValue(),
                    ((Number) row.get("cnt")).intValue());
        }

        List<MatchVO> results = new ArrayList<>();
        for (FinanceVO candidate : candidates) {
            results.add(scoreForBank(candidate, fixed, products, history));
        }
        results.sort(Comparator.comparing(MatchVO::getMatchScore).reversed());
        return results.size() > size ? results.subList(0, size) : results;
    }

    /* ---------------- M11-07 银行资料查询 ---------------- */

    @Override
    public BankVO bankProfile() {
        Long bankId = requireBankId(SecurityUtils.currentUser());
        BankVO vo = bankMapper.findVoById(bankId);
        if (vo == null) {
            throw new BizException(FinanceErrorEnum.BANK_PROFILE_INCOMPLETE.getCode(),
                    FinanceErrorEnum.BANK_PROFILE_INCOMPLETE.getDesc());
        }
        return vo;
    }

    /* ---------------- M11-08 银行资料修改 ---------------- */

    @Override
    @Transactional(rollbackFor = Exception.class)
    public BankVO updateBankProfile(BankProfileForm form) {
        LoginUser user = SecurityUtils.currentUser();
        Long bankId = requireBankId(user);
        BankProfileForm input = form == null ? new BankProfileForm() : form;

        Bank update = new Bank();
        update.setId(bankId);
        boolean changed = false;

        if (StringUtils.hasText(input.getLogoFileId())) {
            FileInfo file = requireFile(input.getLogoFileId());
            if (file.getFileType() == null || !file.getFileType().startsWith("image/")) {
                throw new BizException(ResultCodeEnum.PARAM_INVALID, "机构 Logo 必须为图片文件");
            }
            update.setLogoUrl(file.getUrl());
            changed = true;
        }
        if (input.getContactName() != null) {
            update.setContactName(input.getContactName().trim());
            changed = true;
        }
        if (input.getContactPhone() != null) {
            update.setContactPhone(input.getContactPhone().trim());
            changed = true;
        }
        if (input.getAddress() != null) {
            update.setAddress(input.getAddress().trim());
            changed = true;
        }
        if (input.getIntroduction() != null) {
            update.setIntroduction(input.getIntroduction().trim());
            changed = true;
        }

        if (!changed) {
            return bankMapper.findVoById(bankId);
        }
        update.setUpdateBy(Long.valueOf(user.userId()));
        bankMapper.updateProfile(update);
        return bankMapper.findVoById(bankId);
    }

    /* ---------------- M12-12 平台融资监管列表 ---------------- */

    @Override
    public PageResult<FinanceVO> adminFinancesPage(FinanceQuery form) {
        FinanceQuery query = form == null ? new FinanceQuery() : form;
        return queryPage(query);
    }

    /* ---------------- 私有辅助 ---------------- */

    private PageResult<FinanceVO> queryPage(FinanceQuery query) {
        int pageNum = query.getPageNum() == null || query.getPageNum() < 1 ? 1 : query.getPageNum();
        int pageSize = query.getPageSize() == null || query.getPageSize() < 1
                ? DEFAULT_PAGE_SIZE
                : Math.min(query.getPageSize(), MAX_PAGE_SIZE);
        PageHelper.startPage(pageNum, pageSize);
        List<FinanceVO> list = applyMapper.search(query);
        PageInfo<FinanceVO> pageInfo = new PageInfo<>(list);
        return new PageResult<>(pageInfo.getTotal(), pageInfo.getPageNum(), pageInfo.getPageSize(),
                pageInfo.getPages(), pageInfo.getList());
    }

    private FinanceVO detailVo(Long financeId) {
        FinanceVO vo = applyMapper.findVoById(financeId);
        if (vo == null) {
            throw new BizException(FinanceErrorEnum.FINANCE_NOT_FOUND.getCode(),
                    FinanceErrorEnum.FINANCE_NOT_FOUND.getDesc());
        }
        vo.setMaterials(materialMapper.listByFinanceId(financeId));
        vo.setProgress(progressMapper.listByFinanceId(financeId));
        return vo;
    }

    private FinanceApply requireApply(Long financeId) {
        FinanceApply apply = applyMapper.findById(financeId);
        if (apply == null) {
            throw new BizException(FinanceErrorEnum.FINANCE_NOT_FOUND.getCode(),
                    FinanceErrorEnum.FINANCE_NOT_FOUND.getDesc());
        }
        return apply;
    }

    private void requireViewPermission(FinanceApply apply, LoginUser user) {
        boolean admin = user != null && ROLE_ADMIN.equalsIgnoreCase(user.role());
        boolean owner = user != null && String.valueOf(apply.getApplicantId()).equals(user.userId());
        boolean bank = user != null && StringUtils.hasText(user.bankId())
                && String.valueOf(apply.getBankId()).equals(user.bankId());
        if (!admin && !owner && !bank) {
            throw new BizException(FinanceErrorEnum.FINANCE_NOT_OWNER.getCode(),
                    FinanceErrorEnum.FINANCE_NOT_OWNER.getDesc());
        }
    }

    /** 银行端接口统一从令牌解析 bankId，不接受前端传入。 */
    private Long requireBankId(LoginUser user) {
        if (user == null || !StringUtils.hasText(user.bankId())) {
            throw new BizException(FinanceErrorEnum.BANK_PROFILE_INCOMPLETE.getCode(),
                    FinanceErrorEnum.BANK_PROFILE_INCOMPLETE.getDesc());
        }
        Long bankId = parseId(user.bankId(), "银行 ID");
        if (bankMapper.findById(bankId) == null) {
            throw new BizException(FinanceErrorEnum.BANK_PROFILE_INCOMPLETE.getCode(),
                    FinanceErrorEnum.BANK_PROFILE_INCOMPLETE.getDesc());
        }
        return bankId;
    }

    /** 银行只能操作本行受理的申请；管理员不受银行归属限制。 */
    private void requireBankAccess(FinanceApply apply, LoginUser user) {
        if (user == null) {
            throw new BizException(ResultCodeEnum.UNAUTHORIZED);
        }
        if (ROLE_ADMIN.equalsIgnoreCase(user.role())) {
            return;
        }
        if (!StringUtils.hasText(user.bankId())
                || !String.valueOf(apply.getBankId()).equals(user.bankId())) {
            throw new BizException(ResultCodeEnum.FORBIDDEN_DATA, "仅可操作本行受理的融资申请");
        }
    }

    private String reviewOpinion(String action, String remark) {
        if (StringUtils.hasText(remark)) {
            return remark;
        }
        return switch (action) {
            case "APPROVE" -> "审核通过";
            case "REJECT" -> "审核拒绝";
            case "SUPPLEMENT" -> "要求补充材料";
            case "LOAN" -> "登记放款";
            default -> "融资申请进度更新";
        };
    }

    /** 审核结果通过站内通知反馈给申请人。 */
    private void notifyApplicant(FinanceApply apply, Integer target, String remark) {
        String title;
        switch (target.intValue()) {
            case STATUS_APPROVED -> title = "融资申请审核通过";
            case STATUS_REJECTED -> title = "融资申请未通过审核";
            case STATUS_SUPPLEMENT -> title = "融资申请需补充材料";
            case STATUS_LOAN -> title = "融资款项已放款";
            default -> title = "融资申请进度更新";
        }
        String content = StringUtils.hasText(remark)
                ? remark
                : "您的融资申请 " + apply.getFinanceNo() + " 状态已更新";
        notificationService.send(apply.getApplicantId(), NotifyTypeEnum.FINANCE,
                title, content, apply.getId());
    }

    /** 银行端获客匹配打分：产品额度/期限契合 + 待受理状态 + 历史合作。 */
    private MatchVO scoreForBank(FinanceVO candidate, FinanceProduct fixed,
                                 List<FinanceProduct> products, Map<Long, Integer> history) {
        FinanceProduct product = fixed;
        if (product == null && StringUtils.hasText(candidate.getProductId())) {
            Long candidateProductId = parseId(candidate.getProductId(), "融资产品 ID");
            product = products.stream()
                    .filter(item -> candidateProductId.equals(item.getId()))
                    .findFirst()
                    .orElse(null);
        }

        int score = 20;
        List<String> tags = new ArrayList<>();
        if (product != null) {
            if (fitsAmount(product, candidate.getAmount())) {
                score += 40;
                tags.add("额度匹配");
            }
            if (fitsTerm(product, candidate.getTerm())) {
                score += 20;
                tags.add("期限匹配");
            }
        } else if (products.stream()
                .anyMatch(item -> fitsAmount(item, candidate.getAmount())
                        && fitsTerm(item, candidate.getTerm()))) {
            score += 30;
            tags.add("符合本行产品条件");
        }
        if (Integer.valueOf(STATUS_PENDING).equals(candidate.getFinanceStatus())) {
            score += 10;
            tags.add("待受理");
        }
        Integer approved = history.get(parseId(candidate.getApplicantId(), "申请人 ID"));
        if (approved != null && approved > 0) {
            score += Math.min(approved * 5, 20);
            tags.add("历史合作客户");
        }

        MatchVO vo = new MatchVO();
        vo.setFinanceId(candidate.getId());
        vo.setFinanceNo(candidate.getFinanceNo());
        vo.setApplicantName(candidate.getApplicantName());
        vo.setBankId(candidate.getBankId());
        vo.setBankName(candidate.getBankName());
        vo.setAmount(candidate.getAmount());
        vo.setTerm(candidate.getTerm());
        vo.setPurpose(candidate.getPurpose());
        vo.setMatchScore(BigDecimal.valueOf(Math.min(score, 100)));
        vo.setMatchTags(tags);
        vo.setCreatedAt(candidate.getCreatedAt());
        return vo;
    }

    private boolean fitsAmount(FinanceProduct product, BigDecimal amount) {
        if (amount == null) {
            return false;
        }
        return (product.getMinAmount() == null || amount.compareTo(product.getMinAmount()) >= 0)
                && (product.getMaxAmount() == null || amount.compareTo(product.getMaxAmount()) <= 0);
    }

    private boolean fitsTerm(FinanceProduct product, Integer term) {
        if (term == null) {
            return false;
        }
        return (product.getMinTerm() == null || term >= product.getMinTerm())
                && (product.getMaxTerm() == null || term <= product.getMaxTerm());
    }

    private BigDecimal toAmount(Object value) {
        if (value == null) {
            return BigDecimal.ZERO;
        }
        return value instanceof BigDecimal decimal ? decimal : new BigDecimal(value.toString());
    }

    private FinanceProduct resolveProduct(String productId, Long bankId) {
        if (!StringUtils.hasText(productId)) {
            return null;
        }
        FinanceProduct product = productMapper.findById(parseId(productId, "融资产品 ID"));
        if (product == null || !bankId.equals(product.getBankId())
                || !Integer.valueOf(1).equals(product.getStatus())) {
            throw new BizException(ResultCodeEnum.PARAM_INVALID, "融资产品不存在或已下架");
        }
        return product;
    }

    private void validateAmountTerm(BigDecimal amount, Integer term, FinanceProduct product) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BizException(ResultCodeEnum.PARAM_INVALID, "申请金额必须大于 0");
        }
        if (term == null || term < 1 || term > 120) {
            throw new BizException(ResultCodeEnum.PARAM_INVALID, "申请期限需为 1-120 个月");
        }
        if (product == null) {
            return;
        }
        if (product.getMinAmount() != null && amount.compareTo(product.getMinAmount()) < 0
                || product.getMaxAmount() != null && amount.compareTo(product.getMaxAmount()) > 0
                || product.getMinTerm() != null && term < product.getMinTerm()
                || product.getMaxTerm() != null && term > product.getMaxTerm()) {
            throw new BizException(FinanceErrorEnum.AMOUNT_OUT_OF_RANGE.getCode(),
                    FinanceErrorEnum.AMOUNT_OUT_OF_RANGE.getDesc());
        }
    }

    private void saveMaterials(Long financeId, List<FinanceMaterialItemForm> items, Long userId, boolean replace) {
        if (items == null || items.isEmpty()) {
            return;
        }
        for (FinanceMaterialItemForm item : items) {
            String materialType = requireMaterialType(item.getMaterialType());
            FileInfo file = requireFile(item.getFileId());
            if (replace) {
                materialMapper.logicDeleteByType(financeId, materialType);
            }
            insertMaterial(financeId, materialType, file, userId);
        }
    }

    private FinanceMaterial insertMaterial(Long financeId, String materialType, FileInfo file, Long userId) {
        FinanceMaterial material = new FinanceMaterial();
        material.setId(idGenerator.nextId());
        material.setFinanceId(financeId);
        material.setMaterialType(materialType);
        material.setFileId(file.getId());
        material.setFileName(file.getFileName());
        material.setUrl(file.getUrl());
        material.setCreateBy(userId);
        materialMapper.insert(material);
        return material;
    }

    /** 校验必备材料：优先使用产品要求，否则默认身份证。 */
    private void requireMaterials(Long financeId, FinanceProduct product) {
        List<String> required = product == null ? null : parseStringList(product.getRequiredMaterials());
        if (required == null || required.isEmpty()) {
            required = List.of(MATERIAL_ID_CARD);
        }
        Set<String> provided = new HashSet<>(materialMapper.listMaterialTypes(financeId));
        List<String> missing = required.stream().filter(type -> !provided.contains(type)).toList();
        if (!missing.isEmpty()) {
            throw new BizException(FinanceErrorEnum.MATERIAL_MISSING.getCode(),
                    FinanceErrorEnum.MATERIAL_MISSING.getDesc() + "：" + String.join(",", missing));
        }
    }

    private String requireMaterialType(String raw) {
        if (!StringUtils.hasText(raw)) {
            throw new BizException(ResultCodeEnum.PARAM_INVALID, "材料类型不能为空");
        }
        String type = raw.trim().toUpperCase();
        if (!MATERIAL_TYPES.contains(type)) {
            throw new BizException(ResultCodeEnum.PARAM_INVALID, "不支持的材料类型：" + raw);
        }
        return type;
    }

    private FileInfo requireFile(String fileId) {
        FileInfo file = fileInfoMapper.findById(parseId(fileId, "文件 ID"));
        if (file == null) {
            throw new BizException(ResultCodeEnum.FILE_INVALID, "文件不存在或已失效");
        }
        return file;
    }

    private void addProgress(Long financeId, Integer fromStatus, Integer toStatus, String opinion, LoginUser user) {
        FinanceProgress progress = new FinanceProgress();
        progress.setId(idGenerator.nextId());
        progress.setFinanceId(financeId);
        progress.setFromStatus(fromStatus);
        progress.setToStatus(toStatus);
        progress.setOpinion(opinion);
        if (user == null) {
            progress.setOperatorId(0L);
            progress.setOperatorName("系统");
            progress.setOperatorRole("SYSTEM");
        } else {
            Long operatorId = Long.valueOf(user.userId());
            progress.setOperatorId(operatorId);
            User operator = userMapper.findById(operatorId);
            progress.setOperatorName(operator == null ? "用户" + operatorId : operator.getNickname());
            progress.setOperatorRole(user.role());
        }
        progressMapper.insert(progress);
    }

    private FinanceProductVO toProductVO(FinanceProduct product) {
        FinanceProductVO vo = new FinanceProductVO();
        vo.setId(String.valueOf(product.getId()));
        vo.setBankId(String.valueOf(product.getBankId()));
        vo.setName(product.getName());
        vo.setMinAmount(product.getMinAmount());
        vo.setMaxAmount(product.getMaxAmount());
        vo.setMinTerm(product.getMinTerm());
        vo.setMaxTerm(product.getMaxTerm());
        vo.setInterestRate(product.getInterestRate());
        vo.setGuaranteeType(product.getGuaranteeType());
        vo.setRequiredMaterials(parseStringList(product.getRequiredMaterials()));
        vo.setStatus(product.getStatus());
        return vo;
    }

    private MatchVO score(FinanceApply base, FinanceVO candidate) {
        int score = 20;
        List<String> tags = new ArrayList<>();

        if (base.getAmount() != null && candidate.getAmount() != null
                && base.getAmount().compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal ratio = base.getAmount().subtract(candidate.getAmount()).abs()
                    .divide(base.getAmount(), 4, java.math.RoundingMode.HALF_UP);
            if (ratio.compareTo(new BigDecimal("0.30")) <= 0) {
                score += 30;
                tags.add("金额区间相符");
            } else if (ratio.compareTo(new BigDecimal("0.60")) <= 0) {
                score += 15;
                tags.add("金额接近");
            }
        }
        if (base.getTerm() != null && base.getTerm().equals(candidate.getTerm())) {
            score += 20;
            tags.add("期限一致");
        } else if (base.getTerm() != null && candidate.getTerm() != null
                && Math.abs(base.getTerm() - candidate.getTerm()) <= 6) {
            score += 10;
            tags.add("期限接近");
        }
        if (base.getBankId() != null && String.valueOf(base.getBankId()).equals(candidate.getBankId())) {
            score += 15;
            tags.add("同一受理银行");
        }
        if (shareKeyword(base.getPurpose(), candidate.getPurpose())) {
            score += 15;
            tags.add("资金用途相近");
        }

        MatchVO vo = new MatchVO();
        vo.setFinanceId(candidate.getId());
        vo.setFinanceNo(candidate.getFinanceNo());
        vo.setApplicantName(candidate.getApplicantName());
        vo.setBankId(candidate.getBankId());
        vo.setBankName(candidate.getBankName());
        vo.setAmount(candidate.getAmount());
        vo.setTerm(candidate.getTerm());
        vo.setPurpose(candidate.getPurpose());
        vo.setMatchScore(BigDecimal.valueOf(Math.min(score, 100)));
        vo.setMatchTags(tags);
        vo.setCreatedAt(candidate.getCreatedAt());
        return vo;
    }

    private boolean shareKeyword(String left, String right) {
        if (!StringUtils.hasText(left) || !StringUtils.hasText(right)) {
            return false;
        }
        String[] keywords = {"种植", "养殖", "农机", "化肥", "种子", "土地", "收购", "加工", "大棚", "果园", "水产", "畜牧"};
        for (String keyword : keywords) {
            if (left.contains(keyword) && right.contains(keyword)) {
                return true;
            }
        }
        return false;
    }

    private List<String> parseStringList(String json) {
        if (!StringUtils.hasText(json)) {
            return List.of();
        }
        try {
            return objectMapper.readValue(json, STRING_LIST_TYPE);
        } catch (JsonProcessingException e) {
            log.warn("JSON 数组解析失败，已忽略: {}", json);
            return List.of();
        }
    }

    private String generateFinanceNo(Long id) {
        String date = LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE);
        String idStr = String.valueOf(id);
        String seq = idStr.length() > 5 ? idStr.substring(idStr.length() - 5) : String.format("%05d", id);
        return "RZ" + date + seq;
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
