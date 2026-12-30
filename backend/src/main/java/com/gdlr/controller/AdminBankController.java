package com.gdlr.controller;

import com.gdlr.common.api.PageResult;
import com.gdlr.common.api.Result;
import com.gdlr.model.DTO.AdminBankCreateForm;
import com.gdlr.model.DTO.AdminBankPageForm;
import com.gdlr.model.DTO.AdminBankUpdateForm;
import com.gdlr.model.VO.BankVO;
import com.gdlr.service.AdminService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * M12-16 ~ M12-19 银行账号管理。
 */
@RestController
@RequestMapping("/api/admin/banks")
@RequiredArgsConstructor
public class AdminBankController {

    private final AdminService adminService;

    //ADMIN M12-16 银行账号列表
    @GetMapping("/page")
    public Result<PageResult<BankVO>> page(AdminBankPageForm form) {
        return Result.ok(adminService.banks(form));
    }

    //ADMIN M12-17 新增银行账号
    @PostMapping
    public Result<BankVO> create(@Valid @RequestBody AdminBankCreateForm form) {
        return Result.ok(adminService.createBank(form));
    }

    //ADMIN M12-18 修改银行账号
    @PutMapping("/{id}")
    public Result<BankVO> update(@PathVariable("id") String id,
                                 @Valid @RequestBody AdminBankUpdateForm form) {
        return Result.ok(adminService.updateBank(id, form));
    }

    //ADMIN M12-19 停用/删除银行账号
    @DeleteMapping("/{id}")
    public Result<Object> delete(@PathVariable("id") String id) {
        adminService.deleteBank(id);
        return Result.ok(null);
    }
}
