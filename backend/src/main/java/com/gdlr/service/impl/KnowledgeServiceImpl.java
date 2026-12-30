package com.gdlr.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.gdlr.Util.IdGenerator;
import com.gdlr.common.api.PageResult;
import com.gdlr.common.exception.BizException;
import com.gdlr.mapper.CategoryMapper;
import com.gdlr.mapper.FileInfoMapper;
import com.gdlr.mapper.KnowledgeMapper;
import com.gdlr.model.DTO.*;
import com.gdlr.model.ENUMS.KnowledgeErrorEnum;
import com.gdlr.model.ENUMS.ResultCodeEnum;
import com.gdlr.model.QUERY.KnowledgeQuery;
import com.gdlr.model.VO.CategoryVO;
import com.gdlr.model.VO.KnowledgeVO;
import com.gdlr.model.entity.Category;
import com.gdlr.model.entity.FileInfo;
import com.gdlr.model.entity.Knowledge;
import com.gdlr.security.LoginUser;
import com.gdlr.security.SecurityUtils;
import com.gdlr.service.KnowledgeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * M04 农业知识实现：M04-01 ~ M04-12。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class KnowledgeServiceImpl implements KnowledgeService {

    private static final int KNOWLEDGE_DRAFT = 10;
    private static final int KNOWLEDGE_PENDING = 20;
    private static final int KNOWLEDGE_PUBLISHED = 30;
    private static final int KNOWLEDGE_OFF_SHELF = 40;
    private static final int KNOWLEDGE_REJECTED = 50;

    private static final int AUDIT_PENDING = 0;
    private static final int AUDIT_APPROVED = 1;
    private static final int AUDIT_REJECTED = 2;

    private static final int DEFAULT_PAGE_SIZE = 10;
    private static final int MAX_PAGE_SIZE = 100;
    private static final int DEFAULT_RECOMMEND_LIMIT = 4;
    private static final int MAX_RECOMMEND_LIMIT = 10;

    private static final String TYPE_KNOWLEDGE = "KNOWLEDGE";
    private static final String ROLE_ADMIN = "ADMIN";

    private final KnowledgeMapper knowledgeMapper;
    private final CategoryMapper categoryMapper;
    private final FileInfoMapper fileInfoMapper;
    private final IdGenerator idGenerator;

    /* ---------------- M04-01 知识分页查询 ---------------- */

    @Override
    public PageResult<KnowledgeVO> page(KnowledgePageForm form) {
        KnowledgePageForm query = form == null ? new KnowledgePageForm() : form;
        KnowledgeQuery knowledgeQuery = new KnowledgeQuery();
        knowledgeQuery.setPageNum(query.getPageNum());
        knowledgeQuery.setPageSize(query.getPageSize());
        knowledgeQuery.setPublicOnly(true);
        knowledgeQuery.setCategoryId(trim(query.getCategoryId()));
        knowledgeQuery.setSort(query.getSort());
        return queryPage(knowledgeQuery);
    }

    /* ---------------- M04-02 知识条件查询 ---------------- */

    @Override
    public PageResult<KnowledgeVO> search(KnowledgeSearchForm form) {
        KnowledgeSearchForm query = form == null ? new KnowledgeSearchForm() : form;
        KnowledgeQuery knowledgeQuery = new KnowledgeQuery();
        knowledgeQuery.setPageNum(query.getPageNum());
        knowledgeQuery.setPageSize(query.getPageSize());
        knowledgeQuery.setPublicOnly(true);
        knowledgeQuery.setKeyword(trim(query.getKeyword()));
        knowledgeQuery.setCategoryId(trim(query.getCategoryId()));
        knowledgeQuery.setStartTime(trim(query.getStartTime()));
        knowledgeQuery.setEndTime(trim(query.getEndTime()));
        knowledgeQuery.setSort("latest");
        return queryPage(knowledgeQuery);
    }

    /* ---------------- M04-03 知识详情 ---------------- */

    @Override
    public KnowledgeVO detail(String id) {
        Long knowledgeId = parseId(id, "知识 ID");
        Knowledge knowledge = knowledgeMapper.findById(knowledgeId);
        if (knowledge == null) {
            throw new BizException(KnowledgeErrorEnum.KNOWLEDGE_NOT_FOUND.getCode(),
                    KnowledgeErrorEnum.KNOWLEDGE_NOT_FOUND.getDesc());
        }

        if (!isPublished(knowledge)) {
            LoginUser user = currentUserOrNull();
            boolean admin = user != null && ROLE_ADMIN.equalsIgnoreCase(user.role());
            if (!admin && !isOwner(knowledge, user)) {
                // 非公开知识对外按不存在处理
                throw new BizException(KnowledgeErrorEnum.KNOWLEDGE_NOT_FOUND.getCode(),
                        KnowledgeErrorEnum.KNOWLEDGE_NOT_FOUND.getDesc());
            }
        }

        knowledgeMapper.increaseViewCount(knowledgeId);

        KnowledgeVO vo = knowledgeMapper.findVoById(knowledgeId);
        if (vo == null) {
            throw new BizException(KnowledgeErrorEnum.KNOWLEDGE_NOT_FOUND.getCode(),
                    KnowledgeErrorEnum.KNOWLEDGE_NOT_FOUND.getDesc());
        }
        vo.setContent(knowledge.getContent());
        vo.setViewCount((knowledge.getViewCount() == null ? 0 : knowledge.getViewCount()) + 1);
        return vo;
    }

    /* ---------------- M04-04 推荐知识 ---------------- */

    @Override
    public List<KnowledgeVO> recommend(KnowledgeRecommendForm form) {
        KnowledgeRecommendForm query = form == null ? new KnowledgeRecommendForm() : form;
        int limit = query.getLimit() == null || query.getLimit() < 1
                ? DEFAULT_RECOMMEND_LIMIT
                : Math.min(query.getLimit(), MAX_RECOMMEND_LIMIT);
        return knowledgeMapper.recommend(limit);
    }

    /* ---------------- M04-05 我的知识分页 ---------------- */

    @Override
    public PageResult<KnowledgeVO> myPage(KnowledgeMyPageForm form) {
        KnowledgeMyPageForm query = form == null ? new KnowledgeMyPageForm() : form;
        LoginUser user = SecurityUtils.currentUser();
        boolean admin = ROLE_ADMIN.equalsIgnoreCase(user.role());

        KnowledgeQuery knowledgeQuery = new KnowledgeQuery();
        knowledgeQuery.setPageNum(query.getPageNum());
        knowledgeQuery.setPageSize(query.getPageSize());
        knowledgeQuery.setPublicOnly(false);
        if (!admin) {
            knowledgeQuery.setAuthorId(String.valueOf(requireExpertId(user)));
        }
        knowledgeQuery.setKnowledgeStatus(query.getKnowledgeStatus());
        knowledgeQuery.setSort("latest");
        return queryPage(knowledgeQuery);
    }

    /* ---------------- M04-06 新增农业知识 ---------------- */

    @Override
    public KnowledgeVO publish(KnowledgePublishForm form) {
        LoginUser user = SecurityUtils.currentUser();
        Long expertId = requireExpertId(user);
        Long userId = Long.valueOf(user.userId());
        Long categoryId = parseId(form.getCategoryId(), "知识分类 ID");
        requireKnowledgeCategory(categoryId);

        boolean submit = form.getSubmit() == null || form.getSubmit();

        Knowledge knowledge = new Knowledge();
        knowledge.setId(idGenerator.nextId());
        knowledge.setTitle(form.getTitle().trim());
        knowledge.setSummary(form.getSummary());
        knowledge.setContent(form.getContent());
        knowledge.setCoverUrl(resolveFileUrl(form.getCoverFileId()));
        knowledge.setCategoryId(categoryId);
        knowledge.setAuthorId(expertId);
        knowledge.setKnowledgeStatus(submit ? KNOWLEDGE_PENDING : KNOWLEDGE_DRAFT);
        knowledge.setAuditStatus(AUDIT_PENDING);
        knowledge.setCreateBy(userId);
        knowledge.setUpdateBy(userId);
        knowledgeMapper.insert(knowledge);

        return buildVoWithContent(knowledge);
    }

    /* ---------------- M04-07 修改农业知识 ---------------- */

    @Override
    public KnowledgeVO modify(String id, KnowledgeModForm form) {
        Long knowledgeId = parseId(id, "知识 ID");
        Knowledge knowledge = knowledgeMapper.findById(knowledgeId);
        if (knowledge == null) {
            throw new BizException(KnowledgeErrorEnum.KNOWLEDGE_NOT_FOUND.getCode(),
                    KnowledgeErrorEnum.KNOWLEDGE_NOT_FOUND.getDesc());
        }
        LoginUser user = SecurityUtils.currentUser();
        if (!isOwner(knowledge, user)) {
            throw new BizException(KnowledgeErrorEnum.KNOWLEDGE_NOT_OWNER.getCode(),
                    KnowledgeErrorEnum.KNOWLEDGE_NOT_OWNER.getDesc());
        }
        if (Integer.valueOf(KNOWLEDGE_PENDING).equals(knowledge.getKnowledgeStatus())) {
            throw new BizException(KnowledgeErrorEnum.KNOWLEDGE_STATUS_NOT_ALLOWED.getCode(),
                    "知识处于审核中，暂不可修改");
        }

        if (StringUtils.hasText(form.getTitle())) {
            String title = form.getTitle().trim();
            if (title.length() < 5 || title.length() > 60) {
                throw new BizException(ResultCodeEnum.PARAM_INVALID, "标题长度需为 5-60 字");
            }
            knowledge.setTitle(title);
        }
        if (StringUtils.hasText(form.getSummary())) {
            String summary = form.getSummary();
            if (summary.length() < 20 || summary.length() > 200) {
                throw new BizException(ResultCodeEnum.PARAM_INVALID, "摘要长度需为 20-200 字");
            }
            knowledge.setSummary(summary);
        }
        if (StringUtils.hasText(form.getContent())) {
            knowledge.setContent(form.getContent());
        }
        if (StringUtils.hasText(form.getCoverFileId())) {
            knowledge.setCoverUrl(resolveFileUrl(form.getCoverFileId()));
        }
        if (StringUtils.hasText(form.getCategoryId())) {
            Long categoryId = parseId(form.getCategoryId(), "知识分类 ID");
            requireKnowledgeCategory(categoryId);
            knowledge.setCategoryId(categoryId);
        }

        // 已发布文章修改后重新进入审核
        boolean submit = form.getSubmit() != null
                ? form.getSubmit()
                : !Integer.valueOf(KNOWLEDGE_DRAFT).equals(knowledge.getKnowledgeStatus());
        knowledge.setKnowledgeStatus(submit ? KNOWLEDGE_PENDING : KNOWLEDGE_DRAFT);
        knowledge.setAuditStatus(AUDIT_PENDING);
        knowledge.setAuditRemark(null);
        knowledge.setAuditBy(null);
        knowledge.setAuditTime(null);
        knowledge.setPublishedAt(null);
        knowledge.setUpdateBy(Long.valueOf(user.userId()));
        knowledgeMapper.update(knowledge);

        return buildVoWithContent(knowledge);
    }

    /* ---------------- M04-08 删除农业知识 ---------------- */

    @Override
    public void delete(String id) {
        Long knowledgeId = parseId(id, "知识 ID");
        Knowledge knowledge = knowledgeMapper.findById(knowledgeId);
        if (knowledge == null) {
            throw new BizException(KnowledgeErrorEnum.KNOWLEDGE_NOT_FOUND.getCode(),
                    KnowledgeErrorEnum.KNOWLEDGE_NOT_FOUND.getDesc());
        }
        LoginUser user = SecurityUtils.currentUser();
        boolean admin = ROLE_ADMIN.equalsIgnoreCase(user.role());
        if (!admin && !isOwner(knowledge, user)) {
            throw new BizException(KnowledgeErrorEnum.KNOWLEDGE_NOT_OWNER.getCode(),
                    KnowledgeErrorEnum.KNOWLEDGE_NOT_OWNER.getDesc());
        }
        knowledgeMapper.logicDelete(knowledgeId);
    }

    /* ---------------- M04-09 发布/下架知识 ---------------- */

    @Override
    public void changeStatus(String id, KnowledgeStatusForm form) {
        Long knowledgeId = parseId(id, "知识 ID");
        Knowledge knowledge = knowledgeMapper.findById(knowledgeId);
        if (knowledge == null) {
            throw new BizException(KnowledgeErrorEnum.KNOWLEDGE_NOT_FOUND.getCode(),
                    KnowledgeErrorEnum.KNOWLEDGE_NOT_FOUND.getDesc());
        }
        LoginUser user = SecurityUtils.currentUser();
        boolean admin = ROLE_ADMIN.equalsIgnoreCase(user.role());
        if (!admin && !isOwner(knowledge, user)) {
            throw new BizException(KnowledgeErrorEnum.KNOWLEDGE_NOT_OWNER.getCode(),
                    KnowledgeErrorEnum.KNOWLEDGE_NOT_OWNER.getDesc());
        }

        int target = form.getKnowledgeStatus();
        if (target != KNOWLEDGE_PUBLISHED && target != KNOWLEDGE_OFF_SHELF) {
            throw new BizException(ResultCodeEnum.PARAM_INVALID, "目标状态仅支持 30 发布、40 下架");
        }
        if (target == KNOWLEDGE_PUBLISHED && !Integer.valueOf(AUDIT_APPROVED).equals(knowledge.getAuditStatus())) {
            throw new BizException(KnowledgeErrorEnum.KNOWLEDGE_STATUS_NOT_ALLOWED.getCode(),
                    "审核未通过的知识不允许发布");
        }
        knowledgeMapper.updateStatus(knowledgeId, target, Long.valueOf(user.userId()));
    }

    /* ---------------- M04-10 知识审核列表 ---------------- */

    @Override
    public PageResult<KnowledgeVO> auditPage(KnowledgeAuditPageForm form) {
        KnowledgeAuditPageForm query = form == null ? new KnowledgeAuditPageForm() : form;
        KnowledgeQuery knowledgeQuery = new KnowledgeQuery();
        knowledgeQuery.setPageNum(query.getPageNum());
        knowledgeQuery.setPageSize(query.getPageSize());
        knowledgeQuery.setPublicOnly(false);
        knowledgeQuery.setAuditStatus(query.getAuditStatus());
        knowledgeQuery.setKeyword(trim(query.getKeyword()));
        knowledgeQuery.setSort("latest");
        return queryPage(knowledgeQuery);
    }

    /* ---------------- M04-11 知识审核 ---------------- */

    @Override
    public void audit(String id, KnowledgeAuditForm form) {
        Long knowledgeId = parseId(id, "知识 ID");
        Knowledge knowledge = knowledgeMapper.findById(knowledgeId);
        if (knowledge == null) {
            throw new BizException(KnowledgeErrorEnum.KNOWLEDGE_NOT_FOUND.getCode(),
                    KnowledgeErrorEnum.KNOWLEDGE_NOT_FOUND.getDesc());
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
                ? Integer.valueOf(AUDIT_APPROVED).equals(knowledge.getAuditStatus())
                    && Integer.valueOf(KNOWLEDGE_PUBLISHED).equals(knowledge.getKnowledgeStatus())
                : Integer.valueOf(AUDIT_REJECTED).equals(knowledge.getAuditStatus());
        if (sameResult) {
            return; // 幂等
        }
        // 只允许审核处于“待审核”状态的知识，避免草稿被直接发布
        if (!Integer.valueOf(AUDIT_PENDING).equals(knowledge.getAuditStatus())
                || !Integer.valueOf(KNOWLEDGE_PENDING).equals(knowledge.getKnowledgeStatus())) {
            throw new BizException(KnowledgeErrorEnum.KNOWLEDGE_STATUS_NOT_ALLOWED.getCode(),
                    "仅待审核的知识可审核");
        }

        if (auditStatus == AUDIT_APPROVED) {
            knowledgeMapper.updateAudit(knowledgeId, AUDIT_APPROVED, KNOWLEDGE_PUBLISHED,
                    form.getAuditRemark(), auditorId);
        } else {
            knowledgeMapper.updateAudit(knowledgeId, AUDIT_REJECTED, KNOWLEDGE_REJECTED,
                    form.getAuditRemark(), auditorId);
        }
    }

    /* ---------------- M04-12 知识分类列表 ---------------- */

    @Override
    public List<CategoryVO> categories() {
        List<Category> categories = categoryMapper.listByType(TYPE_KNOWLEDGE, true);
        if (categories.isEmpty()) {
            return List.of();
        }

        Map<Long, Integer> counts = new HashMap<>();
        for (Map<String, Object> row : knowledgeMapper.countPublishedGroupByCategory()) {
            Object categoryId = row.get("categoryId");
            Object count = row.get("cnt");
            if (categoryId instanceof Number id && count instanceof Number c) {
                counts.put(id.longValue(), c.intValue());
            }
        }

        Map<Long, CategoryVO> voMap = new LinkedHashMap<>();
        for (Category category : categories) {
            CategoryVO vo = new CategoryVO();
            vo.setId(String.valueOf(category.getId()));
            vo.setName(category.getName());
            vo.setParentId(category.getParentId() == null ? "0" : String.valueOf(category.getParentId()));
            vo.setLevel(category.getLevel());
            vo.setIconUrl(category.getIconUrl());
            vo.setSort(category.getSort());
            vo.setGoodsCount(counts.getOrDefault(category.getId(), 0));
            vo.setChildren(new ArrayList<>());
            voMap.put(category.getId(), vo);
        }

        List<CategoryVO> roots = new ArrayList<>();
        for (Category category : categories) {
            CategoryVO vo = voMap.get(category.getId());
            CategoryVO parent = category.getParentId() == null ? null : voMap.get(category.getParentId());
            if (parent == null) {
                roots.add(vo);
            } else {
                parent.getChildren().add(vo);
            }
        }
        for (CategoryVO root : roots) {
            aggregateCount(root);
        }
        return roots;
    }

    /* ---------------- 私有辅助 ---------------- */

    private PageResult<KnowledgeVO> queryPage(KnowledgeQuery query) {
        int pageNum = query.getPageNum() == null || query.getPageNum() < 1 ? 1 : query.getPageNum();
        int pageSize = query.getPageSize() == null || query.getPageSize() < 1
                ? DEFAULT_PAGE_SIZE
                : Math.min(query.getPageSize(), MAX_PAGE_SIZE);

        PageHelper.startPage(pageNum, pageSize);
        List<KnowledgeVO> list = knowledgeMapper.search(query);
        PageInfo<KnowledgeVO> pageInfo = new PageInfo<>(list);

        return new PageResult<>(pageInfo.getTotal(), pageInfo.getPageNum(), pageInfo.getPageSize(),
                pageInfo.getPages(), pageInfo.getList());
    }

    private KnowledgeVO buildVoWithContent(Knowledge knowledge) {
        KnowledgeVO vo = knowledgeMapper.findVoById(knowledge.getId());
        if (vo == null) {
            throw new BizException(KnowledgeErrorEnum.KNOWLEDGE_NOT_FOUND.getCode(),
                    KnowledgeErrorEnum.KNOWLEDGE_NOT_FOUND.getDesc());
        }
        vo.setContent(knowledge.getContent());
        vo.setViewCount(knowledge.getViewCount() == null ? 0 : knowledge.getViewCount());
        return vo;
    }

    private int aggregateCount(CategoryVO vo) {
        int total = vo.getGoodsCount() == null ? 0 : vo.getGoodsCount();
        for (CategoryVO child : vo.getChildren()) {
            total += aggregateCount(child);
        }
        vo.setGoodsCount(total);
        return total;
    }

    private boolean isPublished(Knowledge knowledge) {
        return Integer.valueOf(KNOWLEDGE_PUBLISHED).equals(knowledge.getKnowledgeStatus())
                && Integer.valueOf(AUDIT_APPROVED).equals(knowledge.getAuditStatus());
    }

    private boolean isOwner(Knowledge knowledge, LoginUser user) {
        return user != null && StringUtils.hasText(user.expertId())
                && String.valueOf(knowledge.getAuthorId()).equals(user.expertId());
    }

    /** 获取当前登录专家的 expertId，未绑定专家信息时拒绝。 */
    private Long requireExpertId(LoginUser user) {
        if (user == null || !StringUtils.hasText(user.expertId())) {
            throw new BizException(ResultCodeEnum.FORBIDDEN, "当前账号未绑定专家信息");
        }
        try {
            return Long.valueOf(user.expertId());
        } catch (NumberFormatException e) {
            throw new BizException(ResultCodeEnum.FORBIDDEN, "专家信息不合法");
        }
    }

    private void requireKnowledgeCategory(Long categoryId) {
        Category category = categoryMapper.findById(categoryId);
        if (category == null || !TYPE_KNOWLEDGE.equals(category.getType())) {
            throw new BizException(ResultCodeEnum.PARAM_INVALID, "知识分类不存在");
        }
    }

    private String resolveFileUrl(String fileId) {
        if (!StringUtils.hasText(fileId)) {
            return null;
        }
        FileInfo file = fileInfoMapper.findById(parseId(fileId, "文件 ID"));
        if (file == null) {
            throw new BizException(ResultCodeEnum.NOT_FOUND, "文件不存在");
        }
        return file.getUrl();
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
