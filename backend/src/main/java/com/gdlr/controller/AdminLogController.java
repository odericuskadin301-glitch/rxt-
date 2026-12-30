package com.gdlr.controller;

import com.gdlr.common.api.PageResult;
import com.gdlr.common.api.Result;
import com.gdlr.model.QUERY.LogQuery;
import com.gdlr.model.VO.LogVO;
import com.gdlr.service.AdminService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * M12-14 操作日志查询。
 */
@RestController
@RequestMapping("/api/admin/logs")
@RequiredArgsConstructor
public class AdminLogController {

    private final AdminService adminService;

    //ADMIN M12-14 操作日志查询
    @GetMapping("/page")
    public Result<PageResult<LogVO>> page(LogQuery query) {
        return Result.ok(adminService.logs(query));
    }
}
