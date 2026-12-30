package com.gdlr.controller;

import com.gdlr.common.api.Result;
import com.gdlr.model.DTO.DictSaveForm;
import com.gdlr.service.AdminService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * M12-15 字典维护（整体覆盖保存）。
 */
@RestController
@RequestMapping("/api/admin/dictionaries")
@RequiredArgsConstructor
public class AdminDictController {

    private final AdminService adminService;

    //ADMIN M12-15 字典维护
    @PutMapping("/{type}")
    public Result<Object> save(@PathVariable("type") String type,
                               @Valid @RequestBody DictSaveForm form) {
        adminService.saveDict(type, form);
        return Result.ok(null);
    }
}
