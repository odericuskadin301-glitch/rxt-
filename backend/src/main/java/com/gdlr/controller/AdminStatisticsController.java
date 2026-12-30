package com.gdlr.controller;

import com.gdlr.common.api.Result;
import com.gdlr.model.VO.StatisticsVO;
import com.gdlr.service.AdminService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * M12-01 平台概览统计。
 */
@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminStatisticsController {

    private final AdminService adminService;

    //ADMIN M12-01 平台概览统计
    @GetMapping("/statistics")
    public Result<StatisticsVO> statistics() {
        return Result.ok(adminService.statistics());
    }
}
