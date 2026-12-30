package com.gdlr.controller;

import com.gdlr.common.api.Result;
import com.gdlr.model.VO.BankVO;
import com.gdlr.model.VO.FinanceProductVO;
import com.gdlr.service.FinanceService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/banks")
@RequiredArgsConstructor
public class BankController {
    private final FinanceService financeService;

    //匿名 M10-01 银行列表
    @GetMapping("/list")
    public Result<List<BankVO>> list(@RequestParam(value = "keyword", required = false) String keyword) {
        return Result.ok(financeService.banks(keyword));
    }

    //匿名 M10-02 银行详情
    @GetMapping("/{id}")
    public Result<BankVO> detail(@PathVariable("id") String id) {
        return Result.ok(financeService.bankDetail(id));
    }

    //匿名 M10-03 银行融资产品列表
    @GetMapping("/{id}/products")
    public Result<List<FinanceProductVO>> products(@PathVariable("id") String id) {
        return Result.ok(financeService.bankProducts(id));
    }
}
