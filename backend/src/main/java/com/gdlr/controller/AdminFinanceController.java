package com.gdlr.controller;

import com.gdlr.common.api.PageResult;
import com.gdlr.common.api.Result;
import com.gdlr.model.QUERY.FinanceQuery;
import com.gdlr.model.VO.FinanceVO;
import com.gdlr.service.FinanceService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * M12-12 / M12-13 融资监管（只读）。
 */
@RestController
@RequestMapping("/api/admin/finances")
@RequiredArgsConstructor
public class AdminFinanceController {

    private final FinanceService financeService;

    //ADMIN M12-12 融资监管列表
    @GetMapping("/page")
    public Result<PageResult<FinanceVO>> page(FinanceQuery query) {
        return Result.ok(financeService.adminFinancesPage(query));
    }

    //ADMIN M12-13 融资监管详情
    @GetMapping("/{id}")
    public Result<FinanceVO> detail(@PathVariable("id") String id) {
        return Result.ok(financeService.detail(id));
    }
}
