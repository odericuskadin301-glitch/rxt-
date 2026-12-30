package com.gdlr.controller;

import com.gdlr.common.api.PageResult;
import com.gdlr.common.api.Result;
import com.gdlr.model.DTO.*;
import com.gdlr.model.VO.GoodsVO;
import com.gdlr.service.GoodsService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/goods")
@RequiredArgsConstructor
public class GoodsController {
    private final GoodsService goodsService;

    //匿名 M02-07 商品分页查询
    @GetMapping("/page")
    public Result<PageResult<GoodsVO>> page(GoodsPageForm form) {
        return Result.ok(goodsService.page(form));
    }

    //匿名 M02-08 商品条件查询
    @GetMapping("/search")
    public Result<PageResult<GoodsVO>> search(GoodsSearchForm form) {
        return Result.ok(goodsService.search(form));
    }

    //匿名 M02-09 商品详情
    @GetMapping("/{id}")
    public Result<GoodsVO> detail(@PathVariable("id") String id) {
        return Result.ok(goodsService.detail(id));
    }

    //匿名 M02-10 推荐商品
    @GetMapping("/recommend")
    public Result<List<GoodsVO>> recommend(GoodsRecommendForm form) {
        return Result.ok(goodsService.recommend(form));
    }

    //登录用户 M02-11 我的货源分页
    @GetMapping("/my/page")
    public Result<PageResult<GoodsVO>> myPage(GoodsMyPageForm form) {
        return Result.ok(goodsService.myPage(form));
    }

    //登录用户 M02-12 我的货源条件查询
    @GetMapping("/my/search")
    public Result<PageResult<GoodsVO>> mySearch(GoodsMySearchForm form) {
        return Result.ok(goodsService.mySearch(form));
    }

    //登录用户 M02-13 发布货源
    @PostMapping
    public Result<GoodsVO> publishGoods(@Valid @RequestBody GoodsPublishForm form) {
        return Result.ok(goodsService.publishGoods(form));
    }

    //登录用户 M02-14 修改货源
    @PutMapping("/{id}")
    public Result<GoodsVO> modifyGoods(@PathVariable("id") String id, @RequestBody GoodsModForm form) {
        return Result.ok(goodsService.modifyGoods(id, form));
    }

    //登录用户/ADMIN M02-15 删除货源
    @DeleteMapping("/{id}")
    public Result<Object> deleteGoods(@PathVariable("id") String id) {
        goodsService.deleteGoods(id);
        return Result.ok(null);
    }

    //登录用户/ADMIN M02-16 上架/下架商品
    @PutMapping("/{id}/status")
    public Result<Object> changeStatus(@PathVariable("id") String id, @Valid @RequestBody GoodsStatusForm form) {
        goodsService.changeStatus(id, form);
        return Result.ok(null);
    }

    //登录用户 M02-17 调整库存
    @PutMapping("/{id}/stock")
    public Result<Integer> adjustStock(@PathVariable("id") String id, @Valid @RequestBody GoodsStockForm form) {
        return Result.ok(goodsService.adjustStock(id, form));
    }

    //ADMIN M02-18 商品审核列表
    @GetMapping("/audit/page")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<PageResult<GoodsVO>> auditPage(GoodsAuditPageForm form) {
        return Result.ok(goodsService.auditPage(form));
    }

    //ADMIN M02-19 商品审核
    @PutMapping("/{id}/audit")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Object> audit(@PathVariable("id") String id, @Valid @RequestBody GoodsAuditForm form) {
        goodsService.audit(id, form);
        return Result.ok(null);
    }
}
