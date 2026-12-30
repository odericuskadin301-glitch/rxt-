package com.gdlr.service;

import com.gdlr.common.api.PageResult;
import com.gdlr.model.DTO.*;
import com.gdlr.model.VO.GoodsVO;
import jakarta.validation.Valid;

import java.util.List;

/**
 * M02 商品货源。
 */
public interface GoodsService {
    PageResult<GoodsVO> page(GoodsPageForm form);

    PageResult<GoodsVO> search(GoodsSearchForm form);

    GoodsVO detail(String id);

    List<GoodsVO> recommend(GoodsRecommendForm form);

    PageResult<GoodsVO> myPage(GoodsMyPageForm form);

    PageResult<GoodsVO> mySearch(GoodsMySearchForm form);

    GoodsVO publishGoods(@Valid GoodsPublishForm form);

    GoodsVO modifyGoods(String id, GoodsModForm form);

    void deleteGoods(String id);

    void changeStatus(String id, GoodsStatusForm form);

    Integer adjustStock(String id, GoodsStockForm form);

    PageResult<GoodsVO> auditPage(GoodsAuditPageForm form);

    void audit(String id, GoodsAuditForm form);
}
