package com.gdlr.controller;

import com.gdlr.common.api.PageResult;
import com.gdlr.common.api.Result;
import com.gdlr.model.DTO.*;
import com.gdlr.model.VO.CommentVO;
import com.gdlr.service.CommentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/comments")
@RequiredArgsConstructor
public class CommentController {
    private final CommentService commentService;

    //匿名 M05-01 评论列表
    @GetMapping
    public Result<PageResult<CommentVO>> list(@Valid CommentListForm form) {
        return Result.ok(commentService.list(form));
    }

    //登录用户 M05-02 发表评论
    @PostMapping
    public Result<CommentVO> create(@Valid @RequestBody CommentCreateForm form) {
        return Result.ok(commentService.create(form));
    }

    //登录用户/ADMIN M05-03 删除评论
    @DeleteMapping("/{id}")
    public Result<Object> delete(@PathVariable("id") String id) {
        commentService.delete(id);
        return Result.ok(null);
    }

    //登录用户 M05-04 我的评论
    @GetMapping("/my/page")
    public Result<PageResult<CommentVO>> myPage(CommentMyPageForm form) {
        return Result.ok(commentService.myPage(form));
    }

    //ADMIN M05-05 评论管理列表
    @GetMapping("/manage/page")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<PageResult<CommentVO>> managePage(CommentManagePageForm form) {
        return Result.ok(commentService.managePage(form));
    }

    //ADMIN M05-06 隐藏/恢复评论
    @PutMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Object> changeStatus(@PathVariable("id") String id, @Valid @RequestBody CommentStatusForm form) {
        commentService.changeStatus(id, form);
        return Result.ok(null);
    }
}
