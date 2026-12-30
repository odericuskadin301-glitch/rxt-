package com.gdlr.controller;

import com.gdlr.common.api.Result;
import com.gdlr.model.DTO.ScheduleCreateForm;
import com.gdlr.model.VO.ScheduleVO;
import com.gdlr.service.AppointmentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * M07-01 / M07-10 / M07-11：专家可预约时段
 */
@RestController
@RequestMapping("/api/experts")
@RequiredArgsConstructor
public class ScheduleController {
    private final AppointmentService appointmentService;

    //登录用户 M07-01 查询专家可预约时段
    @GetMapping("/{id}/schedules")
    public Result<List<ScheduleVO>> availableSchedules(@PathVariable("id") String id,
                                                       @RequestParam(value = "date", required = false) String date) {
        return Result.ok(appointmentService.availableSchedules(id, date));
    }

    //EXPERT M07-10 新增可预约时段
    @PostMapping("/me/schedules")
    @PreAuthorize("hasRole('EXPERT')")
    public Result<ScheduleVO> createSchedule(@Valid @RequestBody ScheduleCreateForm form) {
        return Result.ok(appointmentService.createSchedule(form));
    }

    //EXPERT M07-11 删除可预约时段
    @DeleteMapping("/me/schedules/{id}")
    @PreAuthorize("hasRole('EXPERT')")
    public Result<Object> deleteSchedule(@PathVariable("id") String id) {
        appointmentService.deleteSchedule(id);
        return Result.ok(null);
    }
}
