package com.gdlr.controller;

import com.gdlr.common.api.PageResult;
import com.gdlr.common.api.Result;
import com.gdlr.model.DTO.*;
import com.gdlr.model.VO.DemandVO;
import com.gdlr.service.DemandService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/demands")
@RequiredArgsConstructor
public class DemandController {
    private final DemandService demandService;

    //匿名 M03-01 需求分页查询
    @GetMapping("/page")
    public Result<PageResult<DemandVO>> page(DemandPageForm form) {
        return Result.ok(demandService.page(form));
    }

    //匿名 M03-02 需求条件查询
    @GetMapping("/search")
    public Result<PageResult<DemandVO>> search(DemandSearchForm form) {
        return Result.ok(demandService.search(form));
    }

    //匿名 M03-03 需求详情
    @GetMapping("/{id}")
    public Result<DemandVO> detail(@PathVariable("id") String id) {
        return Result.ok(demandService.detail(id));
    }

    //匿名 M03-04 最新/推荐需求
    @GetMapping("/recommend")
    public Result<List<DemandVO>> recommend(DemandRecommendForm form) {
        return Result.ok(demandService.recommend(form));
    }

    //登录用户 M03-05 我的需求分页
    @GetMapping("/my/page")
    public Result<PageResult<DemandVO>> myPage(DemandMyPageForm form) {
        return Result.ok(demandService.myPage(form));
    }

    //登录用户 M03-06 我的需求条件查询
    @GetMapping("/my/search")
    public Result<PageResult<DemandVO>> mySearch(DemandMySearchForm form) {
        return Result.ok(demandService.mySearch(form));
    }

    //登录用户 M03-07 发布求购需求
    @PostMapping
    public Result<DemandVO> publish(@Valid @RequestBody DemandPublishForm form) {
        return Result.ok(demandService.publish(form));
    }

    //登录用户 M03-08 修改求购需求
    @PutMapping("/{id}")
    public Result<DemandVO> modify(@PathVariable("id") String id, @RequestBody DemandModForm form) {
        return Result.ok(demandService.modify(id, form));
    }

    //登录用户/ADMIN M03-09 删除求购需求
    @DeleteMapping("/{id}")
    public Result<Object> delete(@PathVariable("id") String id) {
        demandService.delete(id);
        return Result.ok(null);
    }

    //登录用户 M03-10 变更需求状态
    @PutMapping("/{id}/status")
    public Result<Object> changeStatus(@PathVariable("id") String id, @Valid @RequestBody DemandStatusForm form) {
        demandService.changeStatus(id, form);
        return Result.ok(null);
    }

    //ADMIN M03-11 需求审核列表
    @GetMapping("/audit/page")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<PageResult<DemandVO>> auditPage(DemandAuditPageForm form) {
        return Result.ok(demandService.auditPage(form));
    }

    //ADMIN M03-12 需求审核
    @PutMapping("/{id}/audit")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Object> audit(@PathVariable("id") String id, @Valid @RequestBody DemandAuditForm form) {
        demandService.audit(id, form);
        return Result.ok(null);
    }
}
