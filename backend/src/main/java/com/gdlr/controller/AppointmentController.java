package com.gdlr.controller;

import com.gdlr.common.api.PageResult;
import com.gdlr.common.api.Result;
import com.gdlr.model.DTO.*;
import com.gdlr.model.VO.AppointmentVO;
import com.gdlr.service.AppointmentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/appointments")
@RequiredArgsConstructor
public class AppointmentController {
    private final AppointmentService appointmentService;

    //登录用户 M07-02 发起预约
    @PostMapping
    public Result<AppointmentVO> create(@Valid @RequestBody AppointmentCreateForm form) {
        return Result.ok(appointmentService.createAppointment(form));
    }

    //登录用户 M07-03 我的预约分页
    @GetMapping("/my/page")
    public Result<PageResult<AppointmentVO>> myPage(AppointmentPageForm form) {
        return Result.ok(appointmentService.myPage(form));
    }

    //登录用户/EXPERT M07-04 预约详情
    @GetMapping("/{id}")
    public Result<AppointmentVO> detail(@PathVariable("id") String id) {
        return Result.ok(appointmentService.detail(id));
    }

    //登录用户 M07-05 修改预约
    @PutMapping("/{id}")
    public Result<AppointmentVO> modify(@PathVariable("id") String id,
                                        @RequestBody AppointmentModForm form) {
        return Result.ok(appointmentService.modify(id, form));
    }

    //登录用户/EXPERT M07-06 取消预约
    @DeleteMapping("/{id}")
    public Result<Object> cancel(@PathVariable("id") String id,
                                 @RequestParam(value = "reason", required = false) String reason) {
        appointmentService.cancel(id, reason);
        return Result.ok(null);
    }

    //EXPERT M07-07 专家预约列表
    @GetMapping("/expert/page")
    @PreAuthorize("hasRole('EXPERT')")
    public Result<PageResult<AppointmentVO>> expertPage(AppointmentPageForm form) {
        return Result.ok(appointmentService.expertPage(form));
    }

    //EXPERT M07-08 专家处理预约
    @PutMapping("/{id}/handle")
    @PreAuthorize("hasRole('EXPERT')")
    public Result<AppointmentVO> handle(@PathVariable("id") String id,
                                        @Valid @RequestBody AppointmentHandleForm form) {
        return Result.ok(appointmentService.handle(id, form));
    }

    //EXPERT M07-09 完成预约
    @PutMapping("/{id}/complete")
    @PreAuthorize("hasRole('EXPERT')")
    public Result<Object> complete(@PathVariable("id") String id,
                                   @Valid @RequestBody AppointmentCompleteForm form) {
        appointmentService.complete(id, form);
        return Result.ok(null);
    }
}
