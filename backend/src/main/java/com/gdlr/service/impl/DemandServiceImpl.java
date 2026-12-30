package com.gdlr.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.gdlr.Util.IdGenerator;
import com.gdlr.common.api.PageResult;
import com.gdlr.common.exception.BizException;
import com.gdlr.mapper.CategoryMapper;
import com.gdlr.mapper.DemandMapper;
import com.gdlr.model.DTO.*;
import com.gdlr.model.ENUMS.DemandErrorEnum;
import com.gdlr.model.ENUMS.ResultCodeEnum;
import com.gdlr.model.QUERY.DemandQuery;
import com.gdlr.model.VO.DemandVO;
import com.gdlr.model.entity.Category;
import com.gdlr.model.entity.Demand;
import com.gdlr.security.LoginUser;
import com.gdlr.security.SecurityUtils;
import com.gdlr.service.DemandService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;

/**
 * M03 求购需求实现：M03-01 ~ M03-12。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DemandServiceImpl implements DemandService {

    private static final int DEMAND_PENDING = 10;
    private static final int DEMAND_IN_PROGRESS = 20;
    private static final int DEMAND_COMPLETED = 30;
    private static final int DEMAND_CLOSED = 40;
    private static final int DEMAND_REJECTED = 50;

    private static final int AUDIT_PENDING = 0;
    private static final int AUDIT_APPROVED = 1;
    private static final int AUDIT_REJECTED = 2;

    private static final int DEFAULT_PAGE_SIZE = 10;
    private static final int MAX_PAGE_SIZE = 100;
    private static final int DEFAULT_RECOMMEND_LIMIT = 6;
    private static final int MAX_RECOMMEND_LIMIT = 20;

    private static final String TYPE_GOODS = "GOODS";
    private static final String ROLE_ADMIN = "ADMIN";

    private final DemandMapper demandMapper;
    private final CategoryMapper categoryMapper;
    private final IdGenerator idGenerator;

    /* ---------------- M03-01 需求分页查询 ---------------- */

    @Override
    public PageResult<DemandVO> page(DemandPageForm form) {
        DemandPageForm query = form == null ? new DemandPageForm() : form;
        DemandQuery demandQuery = new DemandQuery();
        demandQuery.setPageNum(query.getPageNum());
        demandQuery.setPageSize(query.getPageSize());
        demandQuery.setPublicOnly(true);
        demandQuery.setCategoryId(trim(query.getCategoryId()));
        demandQuery.setSort(query.getSort());
        return queryPage(demandQuery, true);
    }

    /* ---------------- M03-02 需求条件查询 ---------------- */

    @Override
    public PageResult<DemandVO> search(DemandSearchForm form) {
        DemandSearchForm query = form == null ? new DemandSearchForm() : form;
        DemandQuery demandQuery = new DemandQuery();
        demandQuery.setPageNum(query.getPageNum());
        demandQuery.setPageSize(query.getPageSize());
        demandQuery.setPublicOnly(true);
        demandQuery.setKeyword(trim(query.getKeyword()));
        demandQuery.setCategoryId(trim(query.getCategoryId()));
        demandQuery.setProvince(trim(query.getProvince()));
        demandQuery.setCity(trim(query.getCity()));
        demandQuery.setSort("latest");
        return queryPage(demandQuery, true);
    }

    /* ---------------- M03-03 需求详情 ---------------- */

    @Override
    public DemandVO detail(String id) {
        Long demandId = parseId(id, "需求 ID");
        Demand demand = demandMapper.findById(demandId);
        if (demand == null) {
            throw new BizException(DemandErrorEnum.DEMAND_NOT_FOUND.getCode(),
                    DemandErrorEnum.DEMAND_NOT_FOUND.getDesc());
        }

        if (!isPublished(demand)) {
            LoginUser user = currentUserOrNull();
            boolean admin = user != null && ROLE_ADMIN.equalsIgnoreCase(user.role());
            boolean owner = user != null && String.valueOf(demand.getPublisherId()).equals(user.userId());
            if (!admin && !owner) {
                // 非公开需求对外按不存在处理，避免泄露未审核数据
                throw new BizException(DemandErrorEnum.DEMAND_NOT_FOUND.getCode(),
                        DemandErrorEnum.DEMAND_NOT_FOUND.getDesc());
            }
        }

        DemandVO vo = demandMapper.findVoById(demandId);
        if (vo == null) {
            throw new BizException(DemandErrorEnum.DEMAND_NOT_FOUND.getCode(),
                    DemandErrorEnum.DEMAND_NOT_FOUND.getDesc());
        }
        maskIfAnonymous(vo);
        return vo;
    }

    /* ---------------- M03-04 最新/推荐需求 ---------------- */

    @Override
    public List<DemandVO> recommend(DemandRecommendForm form) {
        DemandRecommendForm query = form == null ? new DemandRecommendForm() : form;
        int limit = query.getLimit() == null || query.getLimit() < 1
                ? DEFAULT_RECOMMEND_LIMIT
                : Math.min(query.getLimit(), MAX_RECOMMEND_LIMIT);
        List<DemandVO> list = demandMapper.recommend(limit);
        boolean authenticated = currentUserOrNull() != null;
        if (!authenticated) {
            list.forEach(this::maskPhone);
        }
        return list;
    }

    /* ---------------- M03-05 我的需求分页 ---------------- */

    @Override
    public PageResult<DemandVO> myPage(DemandMyPageForm form) {
        DemandMyPageForm query = form == null ? new DemandMyPageForm() : form;
        DemandQuery demandQuery = new DemandQuery();
        demandQuery.setPageNum(query.getPageNum());
        demandQuery.setPageSize(query.getPageSize());
        demandQuery.setPublicOnly(false);
        demandQuery.setPublisherId(String.valueOf(SecurityUtils.currentUserId()));
        demandQuery.setDemandStatus(query.getDemandStatus());
        demandQuery.setSort("latest");
        return queryPage(demandQuery, false);
    }

    /* ---------------- M03-06 我的需求条件查询 ---------------- */

    @Override
    public PageResult<DemandVO> mySearch(DemandMySearchForm form) {
        DemandMySearchForm query = form == null ? new DemandMySearchForm() : form;
        DemandQuery demandQuery = new DemandQuery();
        demandQuery.setPageNum(query.getPageNum());
        demandQuery.setPageSize(query.getPageSize());
        demandQuery.setPublicOnly(false);
        demandQuery.setPublisherId(String.valueOf(SecurityUtils.currentUserId()));
        demandQuery.setKeyword(trim(query.getKeyword()));
        demandQuery.setDemandStatus(query.getDemandStatus());
        demandQuery.setStartTime(trim(query.getStartTime()));
        demandQuery.setEndTime(trim(query.getEndTime()));
        demandQuery.setSort("latest");
        return queryPage(demandQuery, false);
    }

    /* ---------------- M03-07 发布求购需求 ---------------- */

    @Override
    public DemandVO publish(DemandPublishForm form) {
        Long userId = SecurityUtils.currentUserId();
        Long categoryId = parseId(form.getCategoryId(), "品类 ID");
        requireGoodsCategory(categoryId);
        LocalDate deliveryDate = parseDate(form.getDeliveryDate());

        Demand demand = new Demand();
        demand.setId(idGenerator.nextId());
        demand.setTitle(form.getTitle().trim());
        demand.setCategoryId(categoryId);
        demand.setQuantity(form.getQuantity());
        demand.setUnit(form.getUnit().trim());
        demand.setExpectPrice(form.getExpectPrice());
        demand.setDeliveryDate(deliveryDate);
        demand.setProvince(form.getProvince().trim());
        demand.setCity(form.getCity().trim());
        demand.setDescription(form.getDescription());
        demand.setContactName(form.getContactName().trim());
        demand.setContactPhone(form.getContactPhone().trim());
        demand.setDemandStatus(DEMAND_PENDING);
        demand.setAuditStatus(AUDIT_PENDING);
        demand.setPublisherId(userId);
        demand.setCreateBy(userId);
        demand.setUpdateBy(userId);
        demandMapper.insert(demand);

        return buildVo(demand.getId());
    }

    /* ---------------- M03-08 修改求购需求 ---------------- */

    @Override
    public DemandVO modify(String id, DemandModForm form) {
        Long demandId = parseId(id, "需求 ID");
        Demand demand = demandMapper.findById(demandId);
        if (demand == null) {
            throw new BizException(DemandErrorEnum.DEMAND_NOT_FOUND.getCode(),
                    DemandErrorEnum.DEMAND_NOT_FOUND.getDesc());
        }
        Long userId = SecurityUtils.currentUserId();
        if (!userId.equals(demand.getPublisherId())) {
            throw new BizException(DemandErrorEnum.DEMAND_NOT_OWNER.getCode(),
                    DemandErrorEnum.DEMAND_NOT_OWNER.getDesc());
        }
        if (Integer.valueOf(DEMAND_COMPLETED).equals(demand.getDemandStatus())
                || Integer.valueOf(DEMAND_CLOSED).equals(demand.getDemandStatus())) {
            throw new BizException(DemandErrorEnum.DEMAND_STATUS_NOT_ALLOWED.getCode(),
                    DemandErrorEnum.DEMAND_STATUS_NOT_ALLOWED.getDesc());
        }

        if (StringUtils.hasText(form.getTitle())) {
            String title = form.getTitle().trim();
            if (title.length() < 5 || title.length() > 50) {
                throw new BizException(ResultCodeEnum.PARAM_INVALID, "需求标题长度需为 5-50 字");
            }
            demand.setTitle(title);
        }
        if (StringUtils.hasText(form.getCategoryId())) {
            Long categoryId = parseId(form.getCategoryId(), "品类 ID");
            requireGoodsCategory(categoryId);
            demand.setCategoryId(categoryId);
        }
        if (form.getQuantity() != null) {
            if (form.getQuantity().compareTo(BigDecimal.ZERO) <= 0) {
                throw new BizException(ResultCodeEnum.PARAM_INVALID, "求购数量必须大于 0");
            }
            demand.setQuantity(form.getQuantity());
        }
        if (StringUtils.hasText(form.getUnit())) {
            demand.setUnit(form.getUnit().trim());
        }
        if (form.getExpectPrice() != null) {
            demand.setExpectPrice(form.getExpectPrice());
        }
        if (StringUtils.hasText(form.getDeliveryDate())) {
            demand.setDeliveryDate(parseDate(form.getDeliveryDate()));
        }
        if (StringUtils.hasText(form.getProvince())) {
            demand.setProvince(form.getProvince().trim());
        }
        if (StringUtils.hasText(form.getCity())) {
            demand.setCity(form.getCity().trim());
        }
        if (StringUtils.hasText(form.getDescription())) {
            String description = form.getDescription();
            if (description.length() < 10 || description.length() > 1000) {
                throw new BizException(ResultCodeEnum.PARAM_INVALID, "详细要求长度需为 10-1000 字");
            }
            demand.setDescription(description);
        }
        if (StringUtils.hasText(form.getContactName())) {
            demand.setContactName(form.getContactName().trim());
        }
        if (StringUtils.hasText(form.getContactPhone())) {
            demand.setContactPhone(form.getContactPhone().trim());
        }

        // 修改后重新进入待审核
        demand.setDemandStatus(DEMAND_PENDING);
        demand.setAuditStatus(AUDIT_PENDING);
        demand.setAuditRemark(null);
        demand.setAuditBy(null);
        demand.setAuditTime(null);
        demand.setUpdateBy(userId);
        demandMapper.update(demand);

        return buildVo(demandId);
    }

    /* ---------------- M03-09 删除求购需求 ---------------- */

    @Override
    public void delete(String id) {
        Long demandId = parseId(id, "需求 ID");
        Demand demand = demandMapper.findById(demandId);
        if (demand == null) {
            throw new BizException(DemandErrorEnum.DEMAND_NOT_FOUND.getCode(),
                    DemandErrorEnum.DEMAND_NOT_FOUND.getDesc());
        }
        LoginUser user = SecurityUtils.currentUser();
        boolean admin = ROLE_ADMIN.equalsIgnoreCase(user.role());
        boolean owner = String.valueOf(demand.getPublisherId()).equals(user.userId());
        if (!admin && !owner) {
            throw new BizException(DemandErrorEnum.DEMAND_NOT_OWNER.getCode(),
                    DemandErrorEnum.DEMAND_NOT_OWNER.getDesc());
        }
        demandMapper.logicDelete(demandId);
    }

    /* ---------------- M03-10 变更需求状态 ---------------- */

    @Override
    public void changeStatus(String id, DemandStatusForm form) {
        Long demandId = parseId(id, "需求 ID");
        Demand demand = demandMapper.findById(demandId);
        if (demand == null) {
            throw new BizException(DemandErrorEnum.DEMAND_NOT_FOUND.getCode(),
                    DemandErrorEnum.DEMAND_NOT_FOUND.getDesc());
        }
        Long userId = SecurityUtils.currentUserId();
        if (!userId.equals(demand.getPublisherId())) {
            throw new BizException(DemandErrorEnum.DEMAND_NOT_OWNER.getCode(),
                    DemandErrorEnum.DEMAND_NOT_OWNER.getDesc());
        }

        int target = form.getDemandStatus();
        if (target != DEMAND_COMPLETED && target != DEMAND_CLOSED) {
            throw new BizException(ResultCodeEnum.PARAM_INVALID, "目标状态仅支持 30 已完成、40 已关闭");
        }
        if (!Integer.valueOf(DEMAND_IN_PROGRESS).equals(demand.getDemandStatus())) {
            throw new BizException(DemandErrorEnum.DEMAND_STATUS_NOT_ALLOWED.getCode(),
                    "仅进行中的需求可以变更状态");
        }
        demandMapper.updateStatus(demandId, target, userId);
    }

    /* ---------------- M03-11 需求审核列表 ---------------- */

    @Override
    public PageResult<DemandVO> auditPage(DemandAuditPageForm form) {
        DemandAuditPageForm query = form == null ? new DemandAuditPageForm() : form;
        DemandQuery demandQuery = new DemandQuery();
        demandQuery.setPageNum(query.getPageNum());
        demandQuery.setPageSize(query.getPageSize());
        demandQuery.setPublicOnly(false);
        demandQuery.setAuditStatus(query.getAuditStatus());
        demandQuery.setKeyword(trim(query.getKeyword()));
        demandQuery.setSort("latest");
        return queryPage(demandQuery, false);
    }

    /* ---------------- M03-12 需求审核 ---------------- */

    @Override
    public void audit(String id, DemandAuditForm form) {
        Long demandId = parseId(id, "需求 ID");
        Demand demand = demandMapper.findById(demandId);
        if (demand == null) {
            throw new BizException(DemandErrorEnum.DEMAND_NOT_FOUND.getCode(),
                    DemandErrorEnum.DEMAND_NOT_FOUND.getDesc());
        }

        int auditStatus = form.getAuditStatus();
        if (auditStatus != AUDIT_APPROVED && auditStatus != AUDIT_REJECTED) {
            throw new BizException(ResultCodeEnum.PARAM_INVALID, "审核状态仅支持 1 通过、2 驳回");
        }
        if (auditStatus == AUDIT_REJECTED && !StringUtils.hasText(form.getAuditRemark())) {
            throw new BizException(ResultCodeEnum.PARAM_INVALID, "驳回时必须填写审核意见");
        }
        Long auditorId = SecurityUtils.currentUserId();

        boolean sameResult = auditStatus == AUDIT_APPROVED
                ? Integer.valueOf(AUDIT_APPROVED).equals(demand.getAuditStatus())
                    && Integer.valueOf(DEMAND_IN_PROGRESS).equals(demand.getDemandStatus())
                : Integer.valueOf(AUDIT_REJECTED).equals(demand.getAuditStatus());
        if (sameResult) {
            return; // 幂等
        }
        // 只允许审核处于“待审核”状态的需求，避免已完成/已关闭需求被回退为进行中
        if (!Integer.valueOf(AUDIT_PENDING).equals(demand.getAuditStatus())
                || !Integer.valueOf(DEMAND_PENDING).equals(demand.getDemandStatus())) {
            throw new BizException(DemandErrorEnum.DEMAND_STATUS_NOT_ALLOWED.getCode(),
                    "仅待审核的需求可审核");
        }

        if (auditStatus == AUDIT_APPROVED) {
            demandMapper.updateAudit(demandId, AUDIT_APPROVED, DEMAND_IN_PROGRESS,
                    form.getAuditRemark(), auditorId);
        } else {
            demandMapper.updateAudit(demandId, AUDIT_REJECTED, DEMAND_REJECTED,
                    form.getAuditRemark(), auditorId);
        }
    }

    /* ---------------- 私有辅助 ---------------- */

    private PageResult<DemandVO> queryPage(DemandQuery query, boolean maskAnonymous) {
        int pageNum = query.getPageNum() == null || query.getPageNum() < 1 ? 1 : query.getPageNum();
        int pageSize = query.getPageSize() == null || query.getPageSize() < 1
                ? DEFAULT_PAGE_SIZE
                : Math.min(query.getPageSize(), MAX_PAGE_SIZE);

        PageHelper.startPage(pageNum, pageSize);
        List<DemandVO> list = demandMapper.search(query);
        PageInfo<DemandVO> pageInfo = new PageInfo<>(list);
        if (maskAnonymous && currentUserOrNull() == null) {
            pageInfo.getList().forEach(this::maskPhone);
        }

        return new PageResult<>(pageInfo.getTotal(), pageInfo.getPageNum(), pageInfo.getPageSize(),
                pageInfo.getPages(), pageInfo.getList());
    }

    private DemandVO buildVo(Long demandId) {
        DemandVO vo = demandMapper.findVoById(demandId);
        if (vo == null) {
            throw new BizException(DemandErrorEnum.DEMAND_NOT_FOUND.getCode(),
                    DemandErrorEnum.DEMAND_NOT_FOUND.getDesc());
        }
        return vo;
    }

    private void maskIfAnonymous(DemandVO vo) {
        if (currentUserOrNull() == null) {
            maskPhone(vo);
        }
    }

    /** 手机号脱敏：138****1234。 */
    private void maskPhone(DemandVO vo) {
        String phone = vo.getContactPhone();
        if (phone == null || phone.length() < 7) {
            return;
        }
        vo.setContactPhone(phone.substring(0, 3) + "****" + phone.substring(phone.length() - 4));
    }

    private boolean isPublished(Demand demand) {
        return Integer.valueOf(DEMAND_IN_PROGRESS).equals(demand.getDemandStatus())
                && Integer.valueOf(AUDIT_APPROVED).equals(demand.getAuditStatus());
    }

    private void requireGoodsCategory(Long categoryId) {
        Category category = categoryMapper.findById(categoryId);
        if (category == null || !TYPE_GOODS.equals(category.getType())) {
            throw new BizException(ResultCodeEnum.PARAM_INVALID, "品类不存在");
        }
    }

    private LocalDate parseDate(String date) {
        try {
            return LocalDate.parse(date.trim(), DateTimeFormatter.ISO_LOCAL_DATE);
        } catch (DateTimeParseException e) {
            throw new BizException(ResultCodeEnum.PARAM_INVALID, "期望交付日期格式应为 yyyy-MM-dd");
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

    private LoginUser currentUserOrNull() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof LoginUser loginUser) {
            return loginUser;
        }
        return null;
    }
}
