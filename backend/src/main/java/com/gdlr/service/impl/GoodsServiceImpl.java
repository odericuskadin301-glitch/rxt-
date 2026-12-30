package com.gdlr.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.gdlr.Util.IdGenerator;
import com.gdlr.common.api.PageResult;
import com.gdlr.common.exception.BizException;
import com.gdlr.mapper.CategoryMapper;
import com.gdlr.mapper.FileInfoMapper;
import com.gdlr.mapper.GoodsMapper;
import com.gdlr.model.DTO.*;
import com.gdlr.model.ENUMS.GoodsErrorEnum;
import com.gdlr.model.ENUMS.ResultCodeEnum;
import com.gdlr.model.QUERY.GoodsQuery;
import com.gdlr.model.VO.GoodsVO;
import com.gdlr.model.entity.Category;
import com.gdlr.model.entity.FileInfo;
import com.gdlr.model.entity.Goods;
import com.gdlr.model.entity.GoodsImage;
import com.gdlr.security.LoginUser;
import com.gdlr.security.SecurityUtils;
import com.gdlr.service.GoodsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * M02 商品货源实现：M02-07 ~ M02-19。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class GoodsServiceImpl implements GoodsService {

    /** 商品状态：草稿 */
    private static final int GOODS_DRAFT = 10;
    /** 商品状态：待审核 */
    private static final int GOODS_PENDING = 20;
    /** 商品状态：上架 */
    private static final int GOODS_ON_SALE = 30;
    /** 商品状态：下架 */
    private static final int GOODS_OFF_SALE = 40;
    /** 商品状态：审核驳回 */
    private static final int GOODS_REJECTED = 50;

    /** 审核状态：待审核 */
    private static final int AUDIT_PENDING = 0;
    /** 审核状态：通过 */
    private static final int AUDIT_APPROVED = 1;
    /** 审核状态：驳回 */
    private static final int AUDIT_REJECTED = 2;

    private static final int DEFAULT_PAGE_SIZE = 10;
    private static final int MAX_PAGE_SIZE = 100;
    private static final int MAX_IMAGE_SIZE = 9;
    private static final int DEFAULT_RECOMMEND_LIMIT = 8;
    private static final int MAX_RECOMMEND_LIMIT = 20;

    private static final String TYPE_GOODS = "GOODS";
    private static final String ROLE_ADMIN = "ADMIN";

    private static final TypeReference<Map<String, Object>> ATTRIBUTES_TYPE = new TypeReference<>() {
    };

    private final GoodsMapper goodsMapper;
    private final CategoryMapper categoryMapper;
    private final FileInfoMapper fileInfoMapper;
    private final IdGenerator idGenerator;
    private final ObjectMapper objectMapper;

    /* ---------------- M02-07 商品分页查询 ---------------- */

    @Override
    public PageResult<GoodsVO> page(GoodsPageForm form) {
        GoodsPageForm query = form == null ? new GoodsPageForm() : form;
        GoodsQuery goodsQuery = new GoodsQuery();
        goodsQuery.setPageNum(query.getPageNum());
        goodsQuery.setPageSize(query.getPageSize());
        goodsQuery.setPublicOnly(true);
        goodsQuery.setCategoryIds(resolveCategoryIds(query.getCategoryId()));
        goodsQuery.setSort(query.getSort());
        return queryPage(goodsQuery);
    }

    /* ---------------- M02-08 商品条件查询 ---------------- */

    @Override
    public PageResult<GoodsVO> search(GoodsSearchForm form) {
        GoodsSearchForm query = form == null ? new GoodsSearchForm() : form;
        GoodsQuery goodsQuery = new GoodsQuery();
        goodsQuery.setPageNum(query.getPageNum());
        goodsQuery.setPageSize(query.getPageSize());
        goodsQuery.setPublicOnly(true);
        goodsQuery.setKeyword(trim(query.getKeyword()));
        goodsQuery.setCategoryIds(resolveCategoryIds(query.getCategoryId()));
        goodsQuery.setMinPrice(query.getMinPrice());
        goodsQuery.setMaxPrice(query.getMaxPrice());
        goodsQuery.setOrigin(trim(query.getOrigin()));
        return queryPage(goodsQuery);
    }

    /* ---------------- M02-09 商品详情 ---------------- */

    @Override
    public GoodsVO detail(String id) {
        Long goodsId = parseId(id, "商品 ID");
        Goods goods = goodsMapper.findById(goodsId);
        if (goods == null) {
            throw new BizException(GoodsErrorEnum.GOODS_NOT_FOUND.getCode(),
                    GoodsErrorEnum.GOODS_NOT_FOUND.getDesc());
        }

        if (!isOnSale(goods)) {
            LoginUser user = currentUserOrNull();
            boolean admin = user != null && ROLE_ADMIN.equalsIgnoreCase(user.role());
            boolean owner = user != null && String.valueOf(goods.getSellerId()).equals(user.userId());
            if (!admin && !owner) {
                throw new BizException(GoodsErrorEnum.GOODS_OFF_SALE.getCode(),
                        GoodsErrorEnum.GOODS_OFF_SALE.getDesc());
            }
        }

        goodsMapper.increaseViewCount(goodsId);

        GoodsVO vo = goodsMapper.findVoById(goodsId);
        if (vo == null) {
            throw new BizException(GoodsErrorEnum.GOODS_NOT_FOUND.getCode(),
                    GoodsErrorEnum.GOODS_NOT_FOUND.getDesc());
        }
        vo.setAttributes(parseAttributes(goods.getAttributes()));
        vo.setImages(listImageUrls(goodsId));
        vo.setViewCount((goods.getViewCount() == null ? 0 : goods.getViewCount()) + 1);
        return vo;
    }

    /* ---------------- M02-10 推荐商品 ---------------- */

    @Override
    public List<GoodsVO> recommend(GoodsRecommendForm form) {
        GoodsRecommendForm query = form == null ? new GoodsRecommendForm() : form;
        String type = StringUtils.hasText(query.getType()) ? query.getType().trim().toLowerCase() : "hot";
        int limit = query.getLimit() == null || query.getLimit() < 1
                ? DEFAULT_RECOMMEND_LIMIT
                : Math.min(query.getLimit(), MAX_RECOMMEND_LIMIT);

        List<Long> categoryIds = null;
        if ("category".equals(type)) {
            if (!StringUtils.hasText(query.getCategoryId())) {
                throw new BizException(ResultCodeEnum.PARAM_INVALID, "type=category 时 categoryId 必填");
            }
            categoryIds = resolveCategoryIds(query.getCategoryId());
        }

        List<GoodsVO> list = goodsMapper.recommend(type, categoryIds, limit);
        fillExtras(list);
        return list;
    }

    /* ---------------- M02-11 我的货源分页 ---------------- */

    @Override
    public PageResult<GoodsVO> myPage(GoodsMyPageForm form) {
        GoodsMyPageForm query = form == null ? new GoodsMyPageForm() : form;
        GoodsQuery goodsQuery = new GoodsQuery();
        goodsQuery.setPageNum(query.getPageNum());
        goodsQuery.setPageSize(query.getPageSize());
        goodsQuery.setPublicOnly(false);
        goodsQuery.setSellerId(String.valueOf(SecurityUtils.currentUserId()));
        goodsQuery.setGoodsStatus(query.getGoodsStatus());
        goodsQuery.setSort("latest");
        return queryPage(goodsQuery);
    }

    /* ---------------- M02-12 我的货源条件查询 ---------------- */

    @Override
    public PageResult<GoodsVO> mySearch(GoodsMySearchForm form) {
        GoodsMySearchForm query = form == null ? new GoodsMySearchForm() : form;
        GoodsQuery goodsQuery = new GoodsQuery();
        goodsQuery.setPageNum(query.getPageNum());
        goodsQuery.setPageSize(query.getPageSize());
        goodsQuery.setPublicOnly(false);
        goodsQuery.setSellerId(String.valueOf(SecurityUtils.currentUserId()));
        goodsQuery.setKeyword(trim(query.getKeyword()));
        goodsQuery.setGoodsStatus(query.getGoodsStatus());
        goodsQuery.setAuditStatus(query.getAuditStatus());
        goodsQuery.setStartTime(trim(query.getStartTime()));
        goodsQuery.setEndTime(trim(query.getEndTime()));
        goodsQuery.setSort("latest");
        return queryPage(goodsQuery);
    }

    /* ---------------- M02-13 发布货源 ---------------- */

    @Override
    @Transactional(rollbackFor = Exception.class)
    public GoodsVO publishGoods(GoodsPublishForm form) {
        Long userId = SecurityUtils.currentUserId();
        Long categoryId = parseId(form.getCategoryId(), "分类 ID");
        requireGoodsCategory(categoryId);

        if (form.getImageFileIds() != null && form.getImageFileIds().size() > MAX_IMAGE_SIZE) {
            throw new BizException(ResultCodeEnum.PARAM_INVALID, "详情图最多 " + MAX_IMAGE_SIZE + " 张");
        }

        boolean submit = form.getSubmit() == null || form.getSubmit();

        Goods goods = new Goods();
        goods.setId(idGenerator.nextId());
        goods.setTitle(form.getTitle().trim());
        goods.setCategoryId(categoryId);
        goods.setCoverUrl(resolveFileUrl(form.getCoverFileId()));
        goods.setPrice(form.getPrice());
        goods.setUnit(form.getUnit().trim());
        goods.setStock(form.getStock());
        goods.setOrigin(form.getOrigin().trim());
        goods.setDescription(form.getDescription());
        goods.setAttributes(toAttributesJson(form.getAttributes()));
        goods.setGoodsStatus(submit ? GOODS_PENDING : GOODS_DRAFT);
        goods.setAuditStatus(AUDIT_PENDING);
        goods.setSellerId(userId);
        goods.setCreateBy(userId);
        goods.setUpdateBy(userId);
        goodsMapper.insert(goods);

        replaceImages(goods.getId(), form.getImageFileIds(), userId);
        return buildDetailVo(goods);
    }

    /* ---------------- M02-14 修改货源 ---------------- */

    @Override
    @Transactional(rollbackFor = Exception.class)
    public GoodsVO modifyGoods(String id, GoodsModForm form) {
        Long goodsId = parseId(id, "商品 ID");
        Goods goods = goodsMapper.findById(goodsId);
        if (goods == null) {
            throw new BizException(GoodsErrorEnum.GOODS_NOT_FOUND.getCode(),
                    GoodsErrorEnum.GOODS_NOT_FOUND.getDesc());
        }
        Long userId = SecurityUtils.currentUserId();
        if (!userId.equals(goods.getSellerId())) {
            throw new BizException(GoodsErrorEnum.GOODS_NOT_OWNER.getCode(),
                    GoodsErrorEnum.GOODS_NOT_OWNER.getDesc());
        }

        if (StringUtils.hasText(form.getTitle())) {
            String title = form.getTitle().trim();
            if (title.length() < 5 || title.length() > 50) {
                throw new BizException(ResultCodeEnum.PARAM_INVALID, "标题长度需为 5-50 字");
            }
            goods.setTitle(title);
        }
        if (StringUtils.hasText(form.getCategoryId())) {
            Long categoryId = parseId(form.getCategoryId(), "分类 ID");
            requireGoodsCategory(categoryId);
            goods.setCategoryId(categoryId);
        }
        if (StringUtils.hasText(form.getCoverFileId())) {
            goods.setCoverUrl(resolveFileUrl(form.getCoverFileId()));
        }
        if (form.getPrice() != null) {
            if (form.getPrice().compareTo(BigDecimal.ZERO) <= 0) {
                throw new BizException(ResultCodeEnum.PARAM_INVALID, "价格必须大于 0");
            }
            goods.setPrice(form.getPrice());
        }
        if (StringUtils.hasText(form.getUnit())) {
            goods.setUnit(form.getUnit().trim());
        }
        if (form.getStock() != null) {
            if (form.getStock() < 0) {
                throw new BizException(ResultCodeEnum.PARAM_INVALID, "库存数量不能小于 0");
            }
            goods.setStock(form.getStock());
        }
        if (StringUtils.hasText(form.getOrigin())) {
            goods.setOrigin(form.getOrigin().trim());
        }
        if (StringUtils.hasText(form.getDescription())) {
            String description = form.getDescription();
            if (description.length() < 10 || description.length() > 2000) {
                throw new BizException(ResultCodeEnum.PARAM_INVALID, "商品描述长度需为 10-2000 字");
            }
            goods.setDescription(description);
        }
        if (form.getAttributes() != null) {
            goods.setAttributes(toAttributesJson(form.getAttributes()));
        }
        if (form.getImageFileIds() != null) {
            if (form.getImageFileIds().size() > MAX_IMAGE_SIZE) {
                throw new BizException(ResultCodeEnum.PARAM_INVALID, "详情图最多 " + MAX_IMAGE_SIZE + " 张");
            }
            replaceImages(goodsId, form.getImageFileIds(), userId);
        }

        // 审核中或已上架商品修改后需要重新审核
        if (form.getSubmit() != null) {
            goods.setGoodsStatus(form.getSubmit() ? GOODS_PENDING : GOODS_DRAFT);
        } else if (!Integer.valueOf(GOODS_DRAFT).equals(goods.getGoodsStatus())) {
            goods.setGoodsStatus(GOODS_PENDING);
        }
        goods.setAuditStatus(AUDIT_PENDING);
        goods.setAuditRemark(null);
        goods.setAuditBy(null);
        goods.setAuditTime(null);
        goods.setUpdateBy(userId);
        if (form.getStock() == null) {
            // 未显式调整库存时不回写旧值，避免覆盖并发下单的扣减
            goods.setStock(null);
        }
        goodsMapper.update(goods);

        return buildDetailVo(goods);
    }

    /* ---------------- M02-15 删除货源 ---------------- */

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteGoods(String id) {
        Long goodsId = parseId(id, "商品 ID");
        Goods goods = goodsMapper.findById(goodsId);
        if (goods == null) {
            throw new BizException(GoodsErrorEnum.GOODS_NOT_FOUND.getCode(),
                    GoodsErrorEnum.GOODS_NOT_FOUND.getDesc());
        }
        LoginUser user = SecurityUtils.currentUser();
        boolean admin = ROLE_ADMIN.equalsIgnoreCase(user.role());
        boolean owner = String.valueOf(goods.getSellerId()).equals(user.userId());
        if (!admin && !owner) {
            throw new BizException(GoodsErrorEnum.GOODS_NOT_OWNER.getCode(),
                    GoodsErrorEnum.GOODS_NOT_OWNER.getDesc());
        }
        if (goodsMapper.countUnfinishedOrders(goodsId) > 0) {
            throw new BizException(GoodsErrorEnum.GOODS_HAS_UNFINISHED_ORDER.getCode(),
                    GoodsErrorEnum.GOODS_HAS_UNFINISHED_ORDER.getDesc());
        }
        goodsMapper.deleteImagesByGoodsId(goodsId);
        goodsMapper.logicDelete(goodsId);
    }

    /* ---------------- M02-16 上架/下架商品 ---------------- */

    @Override
    public void changeStatus(String id, GoodsStatusForm form) {
        Long goodsId = parseId(id, "商品 ID");
        Goods goods = goodsMapper.findById(goodsId);
        if (goods == null) {
            throw new BizException(GoodsErrorEnum.GOODS_NOT_FOUND.getCode(),
                    GoodsErrorEnum.GOODS_NOT_FOUND.getDesc());
        }
        LoginUser user = SecurityUtils.currentUser();
        boolean admin = ROLE_ADMIN.equalsIgnoreCase(user.role());
        boolean owner = String.valueOf(goods.getSellerId()).equals(user.userId());
        if (!admin && !owner) {
            throw new BizException(GoodsErrorEnum.GOODS_NOT_OWNER.getCode(),
                    GoodsErrorEnum.GOODS_NOT_OWNER.getDesc());
        }

        int target = form.getGoodsStatus();
        if (target != GOODS_ON_SALE && target != GOODS_OFF_SALE) {
            throw new BizException(ResultCodeEnum.PARAM_INVALID, "目标状态仅支持 30 上架、40 下架");
        }
        if (target == GOODS_ON_SALE && !Integer.valueOf(AUDIT_APPROVED).equals(goods.getAuditStatus())) {
            throw new BizException(GoodsErrorEnum.GOODS_STATUS_NOT_ALLOWED.getCode(),
                    "审核未通过的商品不允许上架");
        }
        goodsMapper.updateStatus(goodsId, target, Long.valueOf(user.userId()));
    }

    /* ---------------- M02-17 调整库存 ---------------- */

    @Override
    public Integer adjustStock(String id, GoodsStockForm form) {
        Long goodsId = parseId(id, "商品 ID");
        Goods goods = goodsMapper.findById(goodsId);
        if (goods == null) {
            throw new BizException(GoodsErrorEnum.GOODS_NOT_FOUND.getCode(),
                    GoodsErrorEnum.GOODS_NOT_FOUND.getDesc());
        }
        Long userId = SecurityUtils.currentUserId();
        if (!userId.equals(goods.getSellerId())) {
            throw new BizException(GoodsErrorEnum.GOODS_NOT_OWNER.getCode(),
                    GoodsErrorEnum.GOODS_NOT_OWNER.getDesc());
        }

        String mode = form.getMode().trim().toUpperCase();
        int quantity = form.getQuantity();
        if ("SET".equals(mode)) {
            if (quantity < 0) {
                throw new BizException(ResultCodeEnum.PARAM_INVALID, "库存不能小于 0");
            }
            goodsMapper.updateStock(goodsId, quantity, userId);
            return quantity;
        }
        if ("INCR".equals(mode)) {
            if (goodsMapper.increaseStock(goodsId, quantity, userId) == 0) {
                throw new BizException(ResultCodeEnum.PARAM_INVALID, "库存不能小于 0");
            }
            Goods latest = goodsMapper.findById(goodsId);
            return latest == null || latest.getStock() == null ? 0 : latest.getStock();
        }
        throw new BizException(ResultCodeEnum.PARAM_INVALID, "mode 仅支持 SET 或 INCR");
    }

    /* ---------------- M02-18 商品审核列表 ---------------- */

    @Override
    public PageResult<GoodsVO> auditPage(GoodsAuditPageForm form) {
        GoodsAuditPageForm query = form == null ? new GoodsAuditPageForm() : form;
        GoodsQuery goodsQuery = new GoodsQuery();
        goodsQuery.setPageNum(query.getPageNum());
        goodsQuery.setPageSize(query.getPageSize());
        goodsQuery.setPublicOnly(false);
        goodsQuery.setAuditStatus(query.getAuditStatus());
        goodsQuery.setKeyword(trim(query.getKeyword()));
        goodsQuery.setSort("latest");
        return queryPage(goodsQuery);
    }

    /* ---------------- M02-19 商品审核 ---------------- */

    @Override
    public void audit(String id, GoodsAuditForm form) {
        Long goodsId = parseId(id, "商品 ID");
        Goods goods = goodsMapper.findById(goodsId);
        if (goods == null) {
            throw new BizException(GoodsErrorEnum.GOODS_NOT_FOUND.getCode(),
                    GoodsErrorEnum.GOODS_NOT_FOUND.getDesc());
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
                ? Integer.valueOf(AUDIT_APPROVED).equals(goods.getAuditStatus())
                    && Integer.valueOf(GOODS_ON_SALE).equals(goods.getGoodsStatus())
                : Integer.valueOf(AUDIT_REJECTED).equals(goods.getAuditStatus());
        if (sameResult) {
            return; // 幂等
        }
        // 只允许审核处于“待审核”状态的商品，避免草稿/下架商品被直接上架
        if (!Integer.valueOf(AUDIT_PENDING).equals(goods.getAuditStatus())
                || !Integer.valueOf(GOODS_PENDING).equals(goods.getGoodsStatus())) {
            throw new BizException(GoodsErrorEnum.GOODS_STATUS_NOT_ALLOWED.getCode(),
                    "仅待审核的商品可审核");
        }

        if (auditStatus == AUDIT_APPROVED) {
            goodsMapper.updateAudit(goodsId, AUDIT_APPROVED, GOODS_ON_SALE, form.getAuditRemark(), auditorId);
        } else {
            goodsMapper.updateAudit(goodsId, AUDIT_REJECTED, GOODS_REJECTED, form.getAuditRemark(), auditorId);
        }
    }

    /* ---------------- 私有辅助 ---------------- */

    private PageResult<GoodsVO> queryPage(GoodsQuery query) {
        int pageNum = query.getPageNum() == null || query.getPageNum() < 1 ? 1 : query.getPageNum();
        int pageSize = query.getPageSize() == null || query.getPageSize() < 1
                ? DEFAULT_PAGE_SIZE
                : Math.min(query.getPageSize(), MAX_PAGE_SIZE);

        // PageHelper 会把分页参数作用于紧随其后的第一条查询，SQL 中无需写 limit
        PageHelper.startPage(pageNum, pageSize);
        List<GoodsVO> list = goodsMapper.search(query);
        PageInfo<GoodsVO> pageInfo = new PageInfo<>(list);
        fillExtras(pageInfo.getList());

        return new PageResult<>(pageInfo.getTotal(), pageInfo.getPageNum(), pageInfo.getPageSize(),
                pageInfo.getPages(), pageInfo.getList());
    }

    /** 批量回填 attributes 与 images，避免列表接口逐条查询。 */
    private void fillExtras(List<GoodsVO> list) {
        if (list == null || list.isEmpty()) {
            return;
        }
        List<Long> ids = new ArrayList<>();
        for (GoodsVO vo : list) {
            Long id = parseIdQuietly(vo.getId());
            if (id != null) {
                ids.add(id);
            }
        }
        if (ids.isEmpty()) {
            return;
        }

        Map<Long, String> attributes = new HashMap<>();
        for (Goods goods : goodsMapper.listAttributesByIds(ids)) {
            attributes.put(goods.getId(), goods.getAttributes());
        }
        Map<Long, List<String>> images = new HashMap<>();
        for (GoodsImage image : goodsMapper.listImagesByGoodsIds(ids)) {
            images.computeIfAbsent(image.getGoodsId(), key -> new ArrayList<>()).add(image.getUrl());
        }

        for (GoodsVO vo : list) {
            Long id = parseIdQuietly(vo.getId());
            if (id == null) {
                continue;
            }
            vo.setAttributes(parseAttributes(attributes.get(id)));
            vo.setImages(images.getOrDefault(id, List.of()));
        }
    }

    private GoodsVO buildDetailVo(Goods goods) {
        GoodsVO vo = goodsMapper.findVoById(goods.getId());
        if (vo == null) {
            throw new BizException(GoodsErrorEnum.GOODS_NOT_FOUND.getCode(),
                    GoodsErrorEnum.GOODS_NOT_FOUND.getDesc());
        }
        vo.setAttributes(parseAttributes(goods.getAttributes()));
        vo.setImages(listImageUrls(goods.getId()));
        vo.setViewCount(goods.getViewCount() == null ? 0 : goods.getViewCount());
        return vo;
    }

    private List<String> listImageUrls(Long goodsId) {
        return goodsMapper.listImages(goodsId).stream().map(GoodsImage::getUrl).toList();
    }

    private void replaceImages(Long goodsId, List<String> fileIds, Long userId) {
        goodsMapper.deleteImagesByGoodsId(goodsId);
        if (fileIds == null || fileIds.isEmpty()) {
            return;
        }
        int sort = 0;
        for (String fileId : fileIds) {
            GoodsImage image = new GoodsImage();
            image.setId(idGenerator.nextId());
            image.setGoodsId(goodsId);
            image.setUrl(resolveFileUrl(fileId));
            image.setSort(sort++);
            image.setCreateBy(userId);
            goodsMapper.insertImage(image);
        }
    }

    private boolean isOnSale(Goods goods) {
        return Integer.valueOf(GOODS_ON_SALE).equals(goods.getGoodsStatus())
                && Integer.valueOf(AUDIT_APPROVED).equals(goods.getAuditStatus());
    }

    private void requireGoodsCategory(Long categoryId) {
        Category category = categoryMapper.findById(categoryId);
        if (category == null || !TYPE_GOODS.equals(category.getType())) {
            throw new BizException(ResultCodeEnum.PARAM_INVALID, "分类不存在");
        }
    }

    /** 展开分类及其子分类 ID，用于“分类含子分类”的筛选。 */
    private List<Long> resolveCategoryIds(String categoryId) {
        if (!StringUtils.hasText(categoryId)) {
            return null;
        }
        Long rootId = parseId(categoryId, "分类 ID");
        if (categoryMapper.findById(rootId) == null) {
            throw new BizException(ResultCodeEnum.PARAM_INVALID, "分类不存在");
        }
        List<Category> all = categoryMapper.listGoodsCategories(false);
        List<Long> ids = new ArrayList<>();
        collectCategoryIds(rootId, all, ids);
        return ids;
    }

    private void collectCategoryIds(Long rootId, List<Category> all, List<Long> collector) {
        collector.add(rootId);
        for (Category category : all) {
            if (rootId.equals(category.getParentId())) {
                collectCategoryIds(category.getId(), all, collector);
            }
        }
    }

    private Map<String, Object> parseAttributes(String attributes) {
        if (!StringUtils.hasText(attributes)) {
            return null;
        }
        try {
            return objectMapper.readValue(attributes, ATTRIBUTES_TYPE);
        } catch (JsonProcessingException e) {
            log.warn("商品扩展属性不是合法 JSON，已忽略: {}", attributes);
            return null;
        }
    }

    private String toAttributesJson(Object attributes) {
        if (attributes == null) {
            return null;
        }
        try {
            return objectMapper.writeValueAsString(attributes);
        } catch (JsonProcessingException e) {
            throw new BizException(ResultCodeEnum.PARAM_INVALID, "扩展属性格式不正确");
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

    private Long parseIdQuietly(String id) {
        try {
            return id == null ? null : Long.valueOf(id.trim());
        } catch (NumberFormatException e) {
            return null;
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
