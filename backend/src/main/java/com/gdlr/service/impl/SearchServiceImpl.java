package com.gdlr.service.impl;

import com.gdlr.common.api.PageResult;
import com.gdlr.common.exception.BizException;
import com.gdlr.model.DTO.DemandSearchForm;
import com.gdlr.model.DTO.ExpertSearchForm;
import com.gdlr.model.DTO.GoodsSearchForm;
import com.gdlr.model.DTO.KnowledgeSearchForm;
import com.gdlr.model.DTO.SearchForm;
import com.gdlr.model.ENUMS.ResultCodeEnum;
import com.gdlr.model.VO.DemandVO;
import com.gdlr.model.VO.ExpertVO;
import com.gdlr.model.VO.GoodsVO;
import com.gdlr.model.VO.KnowledgeVO;
import com.gdlr.model.VO.SearchResultVO;
import com.gdlr.service.DemandService;
import com.gdlr.service.ExpertService;
import com.gdlr.service.GoodsService;
import com.gdlr.service.KnowledgeService;
import com.gdlr.service.SearchService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * M13-06 全站搜索实现。
 * <p>复用各业务模块已有的检索能力，按类型取首页若干条后合并、按发布时间倒序，
 * 再在内存中切出当前页；total 为各类型命中数之和。
 */
@Service
@RequiredArgsConstructor
public class SearchServiceImpl implements SearchService {

    private static final String TYPE_GOODS = "GOODS";
    private static final String TYPE_DEMAND = "DEMAND";
    private static final String TYPE_KNOWLEDGE = "KNOWLEDGE";
    private static final String TYPE_EXPERT = "EXPERT";
    private static final Set<String> TYPES = Set.of(TYPE_GOODS, TYPE_DEMAND, TYPE_KNOWLEDGE, TYPE_EXPERT);

    private static final int DEFAULT_PAGE_SIZE = 10;
    private static final int MAX_PAGE_SIZE = 100;
    /** 单类型最多抓取条数，避免深分页时把整表读入内存 */
    private static final int MAX_FETCH = 200;
    private static final int SUMMARY_LENGTH = 120;

    private final GoodsService goodsService;
    private final DemandService demandService;
    private final KnowledgeService knowledgeService;
    private final ExpertService expertService;

    @Override
    public PageResult<SearchResultVO> search(SearchForm form) {
        SearchForm query = form == null ? new SearchForm() : form;
        String keyword = trim(query.getKeyword());
        if (!StringUtils.hasText(keyword)) {
            throw new BizException(ResultCodeEnum.PARAM_INVALID, "搜索关键词不能为空");
        }

        int pageNum = query.getPageNum() == null || query.getPageNum() < 1 ? 1 : query.getPageNum();
        int pageSize = query.getPageSize() == null || query.getPageSize() < 1
                ? DEFAULT_PAGE_SIZE
                : Math.min(query.getPageSize(), MAX_PAGE_SIZE);
        int fetch = (int) Math.min((long) pageNum * pageSize, MAX_FETCH);
        String type = normalizeType(query.getType());

        List<SearchResultVO> merged = new ArrayList<>();
        long total = 0L;

        if (type == null || TYPE_GOODS.equals(type)) {
            GoodsSearchForm goodsForm = new GoodsSearchForm();
            goodsForm.setKeyword(keyword);
            goodsForm.setPageNum(1);
            goodsForm.setPageSize(fetch);
            PageResult<GoodsVO> result = goodsService.search(goodsForm);
            total += safeTotal(result.getTotal());
            result.getList().forEach(vo -> merged.add(fromGoods(vo)));
        }
        if (type == null || TYPE_DEMAND.equals(type)) {
            DemandSearchForm demandForm = new DemandSearchForm();
            demandForm.setKeyword(keyword);
            demandForm.setPageNum(1);
            demandForm.setPageSize(fetch);
            PageResult<DemandVO> result = demandService.search(demandForm);
            total += safeTotal(result.getTotal());
            result.getList().forEach(vo -> merged.add(fromDemand(vo)));
        }
        if (type == null || TYPE_KNOWLEDGE.equals(type)) {
            KnowledgeSearchForm knowledgeForm = new KnowledgeSearchForm();
            knowledgeForm.setKeyword(keyword);
            knowledgeForm.setPageNum(1);
            knowledgeForm.setPageSize(fetch);
            PageResult<KnowledgeVO> result = knowledgeService.search(knowledgeForm);
            total += safeTotal(result.getTotal());
            result.getList().forEach(vo -> merged.add(fromKnowledge(vo)));
        }
        if (type == null || TYPE_EXPERT.equals(type)) {
            ExpertSearchForm expertForm = new ExpertSearchForm();
            expertForm.setKeyword(keyword);
            expertForm.setPageNum(1);
            expertForm.setPageSize(fetch);
            PageResult<ExpertVO> result = expertService.search(expertForm);
            total += safeTotal(result.getTotal());
            result.getList().forEach(vo -> merged.add(fromExpert(vo)));
        }

        merged.sort(Comparator.comparing(SearchResultVO::getCreatedAt,
                Comparator.nullsLast(Comparator.reverseOrder())));

        long fromLong = (long) (pageNum - 1) * pageSize;
        List<SearchResultVO> list = new ArrayList<>();
        if (fromLong < merged.size()) {
            int from = (int) fromLong;
            int to = (int) Math.min(fromLong + pageSize, merged.size());
            list.addAll(merged.subList(from, to));
        }
        int pages = pageSize <= 0 ? 0 : (int) ((total + pageSize - 1) / pageSize);
        return new PageResult<>(total, pageNum, pageSize, pages, list);
    }

    /* ---------------- 类型映射 ---------------- */

    private SearchResultVO fromGoods(GoodsVO vo) {
        SearchResultVO result = base(TYPE_GOODS, vo.getId(), vo.getTitle(),
                truncate(vo.getDescription()), vo.getCoverUrl(), vo.getCreatedAt());
        Map<String, Object> extra = new LinkedHashMap<>();
        put(extra, "price", vo.getPrice());
        put(extra, "unit", vo.getUnit());
        put(extra, "origin", vo.getOrigin());
        put(extra, "sellerName", vo.getSellerName());
        put(extra, "categoryName", vo.getCategoryName());
        result.setExtra(extra);
        return result;
    }

    private SearchResultVO fromDemand(DemandVO vo) {
        SearchResultVO result = base(TYPE_DEMAND, vo.getId(), vo.getTitle(),
                truncate(vo.getDescription()), null, vo.getCreatedAt());
        Map<String, Object> extra = new LinkedHashMap<>();
        put(extra, "quantity", vo.getQuantity());
        put(extra, "unit", vo.getUnit());
        put(extra, "expectPrice", vo.getExpectPrice());
        put(extra, "province", vo.getProvince());
        put(extra, "city", vo.getCity());
        put(extra, "publisherName", vo.getPublisherName());
        put(extra, "categoryName", vo.getCategoryName());
        result.setExtra(extra);
        return result;
    }

    private SearchResultVO fromKnowledge(KnowledgeVO vo) {
        SearchResultVO result = base(TYPE_KNOWLEDGE, vo.getId(), vo.getTitle(),
                truncate(vo.getSummary()), vo.getCoverUrl(), vo.getCreatedAt());
        Map<String, Object> extra = new LinkedHashMap<>();
        put(extra, "categoryName", vo.getCategoryName());
        put(extra, "authorName", vo.getAuthorName());
        put(extra, "viewCount", vo.getViewCount());
        result.setExtra(extra);
        return result;
    }

    private SearchResultVO fromExpert(ExpertVO vo) {
        SearchResultVO result = base(TYPE_EXPERT, vo.getId(), vo.getName(),
                truncate(vo.getIntroduction()), vo.getAvatarUrl(), vo.getCreatedAt());
        Map<String, Object> extra = new LinkedHashMap<>();
        put(extra, "fieldName", vo.getFieldName());
        put(extra, "title", vo.getTitle());
        put(extra, "organization", vo.getOrganization());
        put(extra, "rating", vo.getRating());
        result.setExtra(extra);
        return result;
    }

    private SearchResultVO base(String type, String id, String title, String summary,
                                String coverUrl, String createdAt) {
        SearchResultVO result = new SearchResultVO();
        result.setType(type);
        result.setId(id);
        result.setTitle(title);
        result.setSummary(summary);
        result.setCoverUrl(coverUrl);
        result.setCreatedAt(createdAt);
        return result;
    }

    private void put(Map<String, Object> target, String key, Object value) {
        if (value != null) {
            target.put(key, value);
        }
    }

    private String normalizeType(String raw) {
        if (!StringUtils.hasText(raw)) {
            return null;
        }
        String type = raw.trim().toUpperCase(Locale.ROOT);
        if (!TYPES.contains(type)) {
            throw new BizException(ResultCodeEnum.PARAM_INVALID, "搜索类型不合法");
        }
        return type;
    }

    private long safeTotal(Long total) {
        return total == null ? 0L : total;
    }

    private String truncate(String text) {
        if (text == null) {
            return null;
        }
        String value = text.trim();
        return value.length() <= SUMMARY_LENGTH ? value : value.substring(0, SUMMARY_LENGTH) + "…";
    }

    private String trim(String value) {
        return value == null ? null : value.trim();
    }
}
