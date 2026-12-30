package com.gdlr.controller;

import com.gdlr.common.api.PageResult;
import com.gdlr.common.api.Result;
import com.gdlr.model.DTO.ExpertModForm;
import com.gdlr.model.DTO.ExpertPageForm;
import com.gdlr.model.DTO.ExpertSearchForm;
import com.gdlr.model.VO.DictItemVO;
import com.gdlr.model.VO.ExpertVO;
import com.gdlr.service.ExpertService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/experts")
@RequiredArgsConstructor
public class ExpertController {
    private final ExpertService expertService;

    //匿名 M06-01 专家分页查询
    @GetMapping("/page")
    public Result<PageResult<ExpertVO>> page(ExpertPageForm form) {
        return Result.ok(expertService.page(form));
    }

    //匿名 M06-02 专家条件查询
    @GetMapping("/search")
    public Result<PageResult<ExpertVO>> search(ExpertSearchForm form) {
        return Result.ok(expertService.search(form));
    }

    //匿名 M06-04 专家领域字典
    @GetMapping("/fields")
    public Result<List<DictItemVO>> fields() {
        return Result.ok(expertService.fields());
    }

    //EXPERT M06-05 查询我的专家资料
    @GetMapping("/me")
    @PreAuthorize("hasRole('EXPERT')")
    public Result<ExpertVO> myProfile() {
        return Result.ok(expertService.myProfile());
    }

    //EXPERT M06-06 修改我的专家资料
    @PutMapping("/me")
    @PreAuthorize("hasRole('EXPERT')")
    public Result<ExpertVO> modProfile(@Valid @RequestBody ExpertModForm form) {
        return Result.ok(expertService.modProfile(form));
    }

    //匿名 M06-03 专家详情
    @GetMapping("/{id}")
    public Result<ExpertVO> detail(@PathVariable("id") String id) {
        return Result.ok(expertService.detail(id));
    }
}
