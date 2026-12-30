package com.gdlr.controller;

import com.gdlr.common.api.PageResult;
import com.gdlr.common.api.Result;
import com.gdlr.model.DTO.*;
import com.gdlr.model.VO.CategoryVO;
import com.gdlr.model.VO.KnowledgeVO;
import com.gdlr.service.KnowledgeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/knowledges")
@RequiredArgsConstructor
public class KnowledgeController {
    private final KnowledgeService knowledgeService;

    //匿名 M04-01 知识分页查询
    @GetMapping("/page")
    public Result<PageResult<KnowledgeVO>> page(KnowledgePageForm form) {
        return Result.ok(knowledgeService.page(form));
    }

    //匿名 M04-02 知识条件查询
    @GetMapping("/search")
    public Result<PageResult<KnowledgeVO>> search(KnowledgeSearchForm form) {
        return Result.ok(knowledgeService.search(form));
    }

    //匿名 M04-03 知识详情
    @GetMapping("/{id}")
    public Result<KnowledgeVO> detail(@PathVariable("id") String id) {
        return Result.ok(knowledgeService.detail(id));
    }

    //匿名 M04-04 推荐知识
    @GetMapping("/recommend")
    public Result<List<KnowledgeVO>> recommend(KnowledgeRecommendForm form) {
        return Result.ok(knowledgeService.recommend(form));
    }

    //EXPERT/ADMIN M04-05 我的知识分页
    @GetMapping("/my/page")
    @PreAuthorize("hasAnyRole('EXPERT','ADMIN')")
    public Result<PageResult<KnowledgeVO>> myPage(KnowledgeMyPageForm form) {
        return Result.ok(knowledgeService.myPage(form));
    }

    //EXPERT M04-06 新增农业知识
    @PostMapping
    @PreAuthorize("hasRole('EXPERT')")
    public Result<KnowledgeVO> publish(@Valid @RequestBody KnowledgePublishForm form) {
        return Result.ok(knowledgeService.publish(form));
    }

    //EXPERT M04-07 修改农业知识
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('EXPERT')")
    public Result<KnowledgeVO> modify(@PathVariable("id") String id, @RequestBody KnowledgeModForm form) {
        return Result.ok(knowledgeService.modify(id, form));
    }

    //EXPERT/ADMIN M04-08 删除农业知识
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('EXPERT','ADMIN')")
    public Result<Object> delete(@PathVariable("id") String id) {
        knowledgeService.delete(id);
        return Result.ok(null);
    }

    //EXPERT/ADMIN M04-09 发布/下架知识
    @PutMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('EXPERT','ADMIN')")
    public Result<Object> changeStatus(@PathVariable("id") String id, @Valid @RequestBody KnowledgeStatusForm form) {
        knowledgeService.changeStatus(id, form);
        return Result.ok(null);
    }

    //ADMIN M04-10 知识审核列表
    @GetMapping("/audit/page")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<PageResult<KnowledgeVO>> auditPage(KnowledgeAuditPageForm form) {
        return Result.ok(knowledgeService.auditPage(form));
    }

    //ADMIN M04-11 知识审核
    @PutMapping("/{id}/audit")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Object> audit(@PathVariable("id") String id, @Valid @RequestBody KnowledgeAuditForm form) {
        knowledgeService.audit(id, form);
        return Result.ok(null);
    }

    //匿名 M04-12 知识分类列表
    @GetMapping("/categories")
    public Result<List<CategoryVO>> categories() {
        return Result.ok(knowledgeService.categories());
    }
}
