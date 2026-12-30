package com.gdlr.controller;

import com.gdlr.common.api.PageResult;
import com.gdlr.common.api.Result;
import com.gdlr.model.DTO.AdminExpertCreateForm;
import com.gdlr.model.DTO.AdminExpertUpdateForm;
import com.gdlr.model.QUERY.ExpertQuery;
import com.gdlr.model.VO.ExpertVO;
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
 * M12-08 ~ M12-11 专家账号管理。
 */
@RestController
@RequestMapping("/api/admin/experts")
@RequiredArgsConstructor
public class AdminExpertController {

    private final AdminService adminService;

    //ADMIN M12-08 专家账号列表
    @GetMapping("/page")
    public Result<PageResult<ExpertVO>> page(ExpertQuery query) {
        return Result.ok(adminService.experts(query));
    }

    //ADMIN M12-09 新增专家账号
    @PostMapping
    public Result<ExpertVO> create(@Valid @RequestBody AdminExpertCreateForm form) {
        return Result.ok(adminService.createExpert(form));
    }

    //ADMIN M12-10 修改专家账号
    @PutMapping("/{id}")
    public Result<ExpertVO> update(@PathVariable("id") String id,
                                   @Valid @RequestBody AdminExpertUpdateForm form) {
        return Result.ok(adminService.updateExpert(id, form));
    }

    //ADMIN M12-11 删除专家账号
    @DeleteMapping("/{id}")
    public Result<Object> delete(@PathVariable("id") String id) {
        adminService.deleteExpert(id);
        return Result.ok(null);
    }
}
