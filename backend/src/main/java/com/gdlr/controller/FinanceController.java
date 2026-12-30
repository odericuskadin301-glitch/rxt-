package com.gdlr.controller;

import com.gdlr.common.api.PageResult;
import com.gdlr.common.api.Result;
import com.gdlr.model.DTO.FinanceCreateForm;
import com.gdlr.model.DTO.FinanceMaterialUploadForm;
import com.gdlr.model.DTO.FinanceModForm;
import com.gdlr.model.DTO.FinancePageForm;
import com.gdlr.model.VO.*;
import com.gdlr.service.FinanceService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/finances")
@RequiredArgsConstructor
public class FinanceController {
    private final FinanceService financeService;

    //登录用户 M10-04 提交融资申请
    @PostMapping
    public Result<FinanceVO> create(@Valid @RequestBody FinanceCreateForm form) {
        return Result.ok(financeService.create(form));
    }

    //登录用户 M10-05 我的融资列表
    @GetMapping("/my/page")
    public Result<PageResult<FinanceVO>> myPage(FinancePageForm form) {
        return Result.ok(financeService.myPage(form));
    }

    //登录用户 M10-15 我的融资状态数量
    @GetMapping("/my/count")
    public Result<FinanceCountVO> myCount() {
        return Result.ok(financeService.myCount());
    }

    //登录用户 M10-14 农户融资智能匹配
    @GetMapping("/match")
    public Result<List<MatchVO>> match(@RequestParam(value = "financeId", required = false) String financeId,
                                       @RequestParam(value = "limit", required = false) Integer limit) {
        return Result.ok(financeService.match(financeId, limit));
    }

    //登录用户/ADMIN M10-06 融资申请详情
    @GetMapping("/{id}")
    public Result<FinanceVO> detail(@PathVariable("id") String id) {
        return Result.ok(financeService.detail(id));
    }

    //登录用户 M10-07 修改融资申请
    @PutMapping("/{id}")
    public Result<FinanceVO> modify(@PathVariable("id") String id, @Valid @RequestBody FinanceModForm form) {
        return Result.ok(financeService.modify(id, form));
    }

    //登录用户 M10-08 撤回/删除融资申请
    @DeleteMapping("/{id}")
    public Result<Object> withdraw(@PathVariable("id") String id,
                                   @RequestParam(value = "reason", required = false) String reason) {
        financeService.withdraw(id, reason);
        return Result.ok(null);
    }

    //登录用户/ADMIN M10-09 按用户查询融资信息
    @GetMapping("/user/{userId}")
    public Result<PageResult<FinanceVO>> byUser(@PathVariable("userId") String userId, FinancePageForm form) {
        return Result.ok(financeService.byUser(userId, form));
    }

    //登录用户 M10-10 上传融资材料
    @PostMapping("/{id}/materials")
    public Result<FinanceMaterialVO> uploadMaterial(@PathVariable("id") String id,
                                                    @Valid @RequestBody FinanceMaterialUploadForm form) {
        return Result.ok(financeService.uploadMaterial(id, form));
    }

    //登录用户/BANK/ADMIN M10-11 融资材料列表
    @GetMapping("/{id}/materials")
    public Result<List<FinanceMaterialVO>> materials(@PathVariable("id") String id) {
        return Result.ok(financeService.materials(id));
    }

    //登录用户 M10-12 删除融资材料
    @DeleteMapping("/{id}/materials/{materialId}")
    public Result<Object> deleteMaterial(@PathVariable("id") String id,
                                         @PathVariable("materialId") String materialId) {
        financeService.deleteMaterial(id, materialId);
        return Result.ok(null);
    }

    //登录用户/BANK/ADMIN M10-13 融资审核进度
    @GetMapping("/{id}/progress")
    public Result<List<FinanceProgressVO>> progress(@PathVariable("id") String id) {
        return Result.ok(financeService.progress(id));
    }
}
