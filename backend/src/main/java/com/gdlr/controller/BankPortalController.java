package com.gdlr.controller;

import com.gdlr.common.api.PageResult;
import com.gdlr.common.api.Result;
import com.gdlr.model.DTO.BankFinancePageForm;
import com.gdlr.model.DTO.BankProfileForm;
import com.gdlr.model.DTO.FinanceReviewForm;
import com.gdlr.model.VO.BankVO;
import com.gdlr.model.VO.FinanceVO;
import com.gdlr.model.VO.MatchVO;
import com.gdlr.model.VO.StatisticsVO;
import com.gdlr.service.FinanceService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * M11 融资服务（银行端）。
 * <p>bankId 一律由令牌解析，不接受前端传入，避免跨行越权。
 */
@RestController
@RequestMapping("/api/bank")
@RequiredArgsConstructor
public class BankPortalController {

    private final FinanceService financeService;

    //BANK M11-01 银行工作台统计
    @GetMapping("/statistics")
    public Result<StatisticsVO> statistics() {
        return Result.ok(financeService.bankStatistics());
    }

    //BANK M11-02 银行端融资申请列表
    @GetMapping("/finances/page")
    public Result<PageResult<FinanceVO>> page(BankFinancePageForm form) {
        return Result.ok(financeService.bankPage(form));
    }

    //BANK M11-06 银行端智能匹配，需排在 /finances/{id} 之前
    @GetMapping("/finances/match")
    public Result<List<MatchVO>> match(@RequestParam(value = "productId", required = false) String productId,
                                       @RequestParam(value = "limit", required = false) Integer limit) {
        return Result.ok(financeService.bankMatch(productId, limit));
    }

    //BANK M11-03 银行端融资申请详情
    @GetMapping("/finances/{id}")
    public Result<FinanceVO> detail(@PathVariable("id") String id) {
        return Result.ok(financeService.bankFinanceDetail(id));
    }

    //BANK M11-04 融资审核
    @PutMapping("/finances/{id}/review")
    public Result<FinanceVO> review(@PathVariable("id") String id,
                                    @Valid @RequestBody FinanceReviewForm form) {
        return Result.ok(financeService.review(id, form));
    }

    //BANK/ADMIN M11-05 银行端删除融资信息
    @DeleteMapping("/finances/{id}")
    public Result<Object> delete(@PathVariable("id") String id,
                                 @RequestParam(value = "reason", required = false) String reason) {
        financeService.bankDelete(id, reason);
        return Result.ok(null);
    }

    //BANK M11-07 银行资料查询
    @GetMapping("/profile")
    public Result<BankVO> profile() {
        return Result.ok(financeService.bankProfile());
    }

    //BANK M11-08 银行资料修改
    @PutMapping("/profile")
    public Result<BankVO> updateProfile(@Valid @RequestBody BankProfileForm form) {
        return Result.ok(financeService.updateBankProfile(form));
    }
}
