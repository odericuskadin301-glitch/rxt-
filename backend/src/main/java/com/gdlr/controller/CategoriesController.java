package com.gdlr.controller;

import com.gdlr.common.api.Result;
import com.gdlr.model.DTO.AddCategoryForm;
import com.gdlr.model.VO.CategoryAttributeVO;
import com.gdlr.model.VO.CategoryVO;
import com.gdlr.service.CategoriesService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/categories")
@RequiredArgsConstructor
public class CategoriesController {
    private final CategoriesService categoriesService;

    //匿名 M02-01 查询分类树
    @GetMapping("/tree")
    public Result<List<CategoryVO>> tree(Boolean onlyEnabled) {
        return Result.ok(categoriesService.tree(onlyEnabled));
    }

    //ADMIN M02-02 新增分类
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Result<CategoryVO> addCategory(@Valid @RequestBody AddCategoryForm form) {
        return Result.ok(categoriesService.addCategory(form));
    }

    //ADMIN M02-03 修改分类
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<CategoryVO> modCategory(@PathVariable("id") String id,
                                          @Valid @RequestBody AddCategoryForm form) {
        return Result.ok(categoriesService.modCategory(id, form));
    }

    //ADMIN M02-04 删除分类
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Object> deleteCategory(@PathVariable("id") String id) {
        categoriesService.deleteCategory(id);
        return Result.ok(null);
    }

    //匿名 M02-05 查询商品模型（分类属性模板）
    @GetMapping("/{id}/attributes")
    public Result<List<CategoryAttributeVO>> attribute(@PathVariable("id") String id) {
        return Result.ok(categoriesService.attribute(id));
    }

    //ADMIN M02-06 保存商品模型（分类属性模板）
    @PutMapping("/{id}/attributes")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Object> saveAttribute(@PathVariable("id") String id,
                                        @RequestBody List<CategoryAttributeVO> attributeList) {
        categoriesService.saveAttribute(id, attributeList);
        return Result.ok(null);
    }
}
