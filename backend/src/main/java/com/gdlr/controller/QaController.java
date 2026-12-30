package com.gdlr.controller;

import com.gdlr.common.api.PageResult;
import com.gdlr.common.api.Result;
import com.gdlr.model.DTO.*;
import com.gdlr.model.VO.AnswerVO;
import com.gdlr.model.VO.QaVO;
import com.gdlr.service.QaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/qa")
@RequiredArgsConstructor
public class QaController {
    private final QaService qaService;

    //匿名 M06-07 问答分页查询
    @GetMapping("/page")
    public Result<PageResult<QaVO>> page(QaPageForm form) {
        return Result.ok(qaService.page(form));
    }

    //匿名 M06-08 问答条件查询
    @GetMapping("/search")
    public Result<PageResult<QaVO>> search(QaSearchForm form) {
        return Result.ok(qaService.search(form));
    }

    //匿名 M06-09 问答详情
    @GetMapping("/{id}")
    public Result<QaVO> detail(@PathVariable("id") String id) {
        return Result.ok(qaService.detail(id));
    }

    //登录用户 M06-10 提交问题
    @PostMapping
    public Result<QaVO> create(@Valid @RequestBody QaCreateForm form) {
        return Result.ok(qaService.create(form));
    }

    //登录用户 M06-11 我的提问分页
    @GetMapping("/my/page")
    public Result<PageResult<QaVO>> myPage(QaMyPageForm form) {
        return Result.ok(qaService.myPage(form));
    }

    //登录用户 M06-12 我的提问详情
    @GetMapping("/my/{id}")
    public Result<QaVO> myDetail(@PathVariable("id") String id) {
        return Result.ok(qaService.myDetail(id));
    }

    //登录用户 M06-13 修改提问
    @PutMapping("/{id}")
    public Result<QaVO> modify(@PathVariable("id") String id, @RequestBody QaModForm form) {
        return Result.ok(qaService.modify(id, form));
    }

    //登录用户/ADMIN M06-14 删除提问
    @DeleteMapping("/{id}")
    public Result<Object> delete(@PathVariable("id") String id) {
        qaService.delete(id);
        return Result.ok(null);
    }

    //登录用户 M06-15 关闭提问
    @PutMapping("/{id}/close")
    public Result<Object> close(@PathVariable("id") String id) {
        qaService.close(id);
        return Result.ok(null);
    }

    //EXPERT M06-16 专家回复问答
    @PostMapping("/{id}/answers")
    @PreAuthorize("hasRole('EXPERT')")
    public Result<AnswerVO> answer(@PathVariable("id") String id, @Valid @RequestBody QaAnswerForm form) {
        return Result.ok(qaService.answer(id, form));
    }

    //EXPERT M06-17 专家待回复问题
    @GetMapping("/expert/pending/page")
    @PreAuthorize("hasRole('EXPERT')")
    public Result<PageResult<QaVO>> expertPending(QaExpertPageForm form) {
        return Result.ok(qaService.expertPending(form));
    }

    //EXPERT M06-18 专家回复记录
    @GetMapping("/expert/answered/page")
    @PreAuthorize("hasRole('EXPERT')")
    public Result<PageResult<QaVO>> expertAnswered(QaExpertPageForm form) {
        return Result.ok(qaService.expertAnswered(form));
    }
}
