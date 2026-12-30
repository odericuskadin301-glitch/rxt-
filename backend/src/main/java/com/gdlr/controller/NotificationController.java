package com.gdlr.controller;

import com.gdlr.common.api.PageResult;
import com.gdlr.common.api.Result;
import com.gdlr.model.DTO.NotificationPageForm;
import com.gdlr.model.VO.NotificationVO;
import com.gdlr.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * M13-08 ~ M13-11 站内通知。
 */
@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

    //登录用户 M13-08 通知列表
    @GetMapping("/page")
    public Result<PageResult<NotificationVO>> page(NotificationPageForm form) {
        return Result.ok(notificationService.page(form));
    }

    //登录用户 M13-09 标记通知已读
    @PutMapping("/{id}/read")
    public Result<Void> markRead(@PathVariable("id") String id) {
        notificationService.markRead(id);
        return Result.ok();
    }

    //登录用户 M13-10 全部标记已读
    @PutMapping("/read-all")
    public Result<Integer> markAllRead() {
        return Result.ok(notificationService.markAllRead());
    }

    //登录用户 M13-11 未读通知数量
    @GetMapping("/unread-count")
    public Result<Integer> unreadCount() {
        return Result.ok(notificationService.unreadCount());
    }
}
