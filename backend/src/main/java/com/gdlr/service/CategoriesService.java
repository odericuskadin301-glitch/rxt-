package com.gdlr.service;

import com.gdlr.model.DTO.AddCategoryForm;
import com.gdlr.model.VO.CategoryAttributeVO;
import com.gdlr.model.VO.CategoryVO;
import jakarta.validation.Valid;

import java.util.List;

/**
 * M02 商品分类与分类属性模板。
 */
public interface CategoriesService {
    List<CategoryVO> tree(Boolean onlyEnabled);

    CategoryVO addCategory(@Valid AddCategoryForm form);

    CategoryVO modCategory(String id, AddCategoryForm form);

    void deleteCategory(String id);

    List<CategoryAttributeVO> attribute(String id);

    void saveAttribute(String id, List<CategoryAttributeVO> attributeList);
}
