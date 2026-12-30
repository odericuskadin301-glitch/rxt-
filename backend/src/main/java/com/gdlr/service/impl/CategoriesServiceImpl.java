package com.gdlr.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.gdlr.Util.IdGenerator;
import com.gdlr.common.exception.BizException;
import com.gdlr.mapper.CategoryMapper;
import com.gdlr.mapper.FileInfoMapper;
import com.gdlr.model.DTO.AddCategoryForm;
import com.gdlr.model.ENUMS.GoodsErrorEnum;
import com.gdlr.model.ENUMS.ResultCodeEnum;
import com.gdlr.model.VO.CategoryAttributeVO;
import com.gdlr.model.VO.CategoryVO;
import com.gdlr.model.entity.Category;
import com.gdlr.model.entity.CategoryAttribute;
import com.gdlr.model.entity.FileInfo;
import com.gdlr.security.LoginUser;
import com.gdlr.service.CategoriesService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Slf4j
@Service
@RequiredArgsConstructor
public class CategoriesServiceImpl implements CategoriesService {
    private static final TypeReference<List<String>> OPTIONS_TYPE = new TypeReference<>() {
    };
    private static final String TYPE_GOODS = "GOODS";
    private static final int MAX_LEVEL = 3;
    private static final Set<String> FIELD_TYPES = Set.of("TEXT", "NUMBER", "SELECT", "DATE");

    private final ObjectMapper objectMapper;
    private final CategoryMapper categoryMapper;
    private final FileInfoMapper fileInfoMapper;
    private final IdGenerator idGenerator;

    /* ---------------- M02-01 查询分类树 ---------------- */

    @Override
    public List<CategoryVO> tree(Boolean onlyEnabled) {
        boolean enabledOnly = onlyEnabled == null || onlyEnabled;
        List<Category> categories = categoryMapper.listGoodsCategories(enabledOnly);
        if (categories.isEmpty()) {
            return List.of();
        }

        Map<Long, Integer> directCounts = loadGoodsCounts();
        Map<Long, CategoryVO> voMap = new LinkedHashMap<>();
        for (Category category : categories) {
            voMap.put(category.getId(), toCategoryVO(category, directCounts.getOrDefault(category.getId(), 0)));
        }

        List<CategoryVO> roots = new ArrayList<>();
        for (Category category : categories) {
            CategoryVO vo = voMap.get(category.getId());
            CategoryVO parent = category.getParentId() == null ? null : voMap.get(category.getParentId());
            if (parent == null) {
                roots.add(vo);
            } else {
                parent.getChildren().add(vo);
            }
        }
        // goodsCount 汇总到父级，表示整棵子树的在售商品数量
        for (CategoryVO root : roots) {
            aggregateGoodsCount(root);
        }
        return roots;
    }

    /** 子分类商品数量向上累加。 */
    private int aggregateGoodsCount(CategoryVO vo) {
        int total = vo.getGoodsCount() == null ? 0 : vo.getGoodsCount();
        for (CategoryVO child : vo.getChildren()) {
            total += aggregateGoodsCount(child);
        }
        vo.setGoodsCount(total);
        return total;
    }

    private Map<Long, Integer> loadGoodsCounts() {
        Map<Long, Integer> counts = new HashMap<>();
        for (Map<String, Object> row : categoryMapper.countOnSaleGroupByCategory()) {
            Object categoryId = row.get("categoryId");
            Object count = row.get("cnt");
            if (categoryId instanceof Number id && count instanceof Number c) {
                counts.put(id.longValue(), c.intValue());
            }
        }
        return counts;
    }

    /* ---------------- M02-02 新增分类 ---------------- */

    @Override
    public CategoryVO addCategory(AddCategoryForm form) {
        Long parentId = 0L;
        int level = 1;
        if (StringUtils.hasText(form.getParentId())) {
            Long pid = parseId(form.getParentId(), "父分类 ID");
            if (pid != 0) {
                Category parent = categoryMapper.findById(pid);
                if (parent == null || !TYPE_GOODS.equals(parent.getType())) {
                    throw new BizException(ResultCodeEnum.PARAM_INVALID, "父分类不存在");
                }
                parentId = pid;
                level = (parent.getLevel() == null ? 1 : parent.getLevel()) + 1;
                if (level > MAX_LEVEL) {
                    throw new BizException(GoodsErrorEnum.CATEGORY_LEVEL_EXCEEDED.getCode(),
                            GoodsErrorEnum.CATEGORY_LEVEL_EXCEEDED.getDesc());
                }
            }
        }

        Category category = new Category();
        category.setId(idGenerator.nextId());
        category.setParentId(parentId);
        category.setName(form.getName().trim());
        category.setType(TYPE_GOODS);
        category.setLevel(level);
        category.setIconUrl(resolveFileUrl(form.getIconFileId()));
        category.setSort(form.getSort() == null ? 0 : form.getSort());
        category.setStatus(1);
        category.setCreateBy(currentUserIdOrNull());
        categoryMapper.insert(category);

        return toCategoryVO(category, 0);
    }

    /* ---------------- M02-03 修改分类 ---------------- */

    @Override
    public CategoryVO modCategory(String id, AddCategoryForm form) {
        Long categoryId = parseId(id, "分类 ID");
        Category category = categoryMapper.findById(categoryId);
        if (category == null) {
            throw new BizException(ResultCodeEnum.NOT_FOUND, "分类不存在");
        }
        if (StringUtils.hasText(form.getName())) {
            category.setName(form.getName().trim());
        }
        if (form.getSort() != null) {
            category.setSort(form.getSort());
        }
        if (StringUtils.hasText(form.getIconFileId())) {
            category.setIconUrl(resolveFileUrl(form.getIconFileId()));
        }
        category.setUpdateBy(currentUserIdOrNull());
        categoryMapper.update(category);

        return toCategoryVO(category, 0);
    }

    /* ---------------- M02-04 删除分类 ---------------- */

    @Override
    public void deleteCategory(String id) {
        Long categoryId = parseId(id, "分类 ID");
        Category category = categoryMapper.findById(categoryId);
        if (category == null) {
            throw new BizException(ResultCodeEnum.NOT_FOUND, "分类不存在");
        }
        if (categoryMapper.countChildren(categoryId) > 0) {
            throw new BizException(GoodsErrorEnum.CATEGORY_HAS_GOODS.getCode(), "分类下仍存在子分类，无法删除");
        }
        if (categoryMapper.countGoods(categoryId) > 0) {
            throw new BizException(GoodsErrorEnum.CATEGORY_HAS_GOODS.getCode(),
                    GoodsErrorEnum.CATEGORY_HAS_GOODS.getDesc());
        }
        categoryMapper.deleteAttributesByCategoryId(categoryId);
        categoryMapper.deleteById(categoryId);
    }

    /* ---------------- M02-05 查询商品模型 ---------------- */

    @Override
    public List<CategoryAttributeVO> attribute(String id) {
        Long categoryId = parseId(id, "分类 ID");
        if (categoryMapper.findById(categoryId) == null) {
            throw new BizException(ResultCodeEnum.NOT_FOUND, "分类不存在");
        }
        return categoryMapper.listByCategoryId(categoryId).stream()
                .map(this::toCategoryAttributeVO)
                .toList();
    }

    /* ---------------- M02-06 保存商品模型 ---------------- */

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveAttribute(String id, List<CategoryAttributeVO> attributeList) {
        Long categoryId = parseId(id, "分类 ID");
        if (categoryMapper.findById(categoryId) == null) {
            throw new BizException(ResultCodeEnum.NOT_FOUND, "分类不存在");
        }

        List<CategoryAttributeVO> list = attributeList == null ? List.of() : attributeList;
        Set<String> keys = new HashSet<>();
        for (CategoryAttributeVO vo : list) {
            if (!StringUtils.hasText(vo.getFieldKey())) {
                throw new BizException(ResultCodeEnum.PARAM_INVALID, "属性编码不能为空");
            }
            if (!keys.add(vo.getFieldKey())) {
                throw new BizException(ResultCodeEnum.PARAM_INVALID, "属性编码重复：" + vo.getFieldKey());
            }
            if (!StringUtils.hasText(vo.getFieldName())) {
                throw new BizException(ResultCodeEnum.PARAM_INVALID, "属性名称不能为空");
            }
            if (vo.getFieldType() == null || !FIELD_TYPES.contains(vo.getFieldType())) {
                throw new BizException(ResultCodeEnum.PARAM_INVALID,
                        "属性类型仅支持 TEXT/NUMBER/SELECT/DATE：" + vo.getFieldKey());
            }
        }

        Long userId = currentUserIdOrNull();
        categoryMapper.deleteAttributesByCategoryId(categoryId);
        int index = 0;
        for (CategoryAttributeVO vo : list) {
            CategoryAttribute attribute = new CategoryAttribute();
            attribute.setId(idGenerator.nextId());
            attribute.setCategoryId(categoryId);
            attribute.setFieldKey(vo.getFieldKey());
            attribute.setFieldName(vo.getFieldName());
            attribute.setFieldType(vo.getFieldType());
            attribute.setOptions(toOptionsJson(vo.getOptions()));
            attribute.setRequired(Boolean.TRUE.equals(vo.getRequired()) ? 1 : 0);
            attribute.setSort(vo.getSort() == null ? index : vo.getSort());
            attribute.setCreateBy(userId);
            categoryMapper.insertAttribute(attribute);
            index++;
        }
    }

    /* ---------------- 私有辅助 ---------------- */

    private CategoryVO toCategoryVO(Category category, int goodsCount) {
        CategoryVO vo = new CategoryVO();
        vo.setId(String.valueOf(category.getId()));
        vo.setName(category.getName());
        vo.setParentId(category.getParentId() == null ? "0" : String.valueOf(category.getParentId()));
        vo.setLevel(category.getLevel());
        vo.setIconUrl(category.getIconUrl());
        vo.setSort(category.getSort());
        vo.setGoodsCount(goodsCount);
        vo.setChildren(new ArrayList<>());
        return vo;
    }

    private CategoryAttributeVO toCategoryAttributeVO(CategoryAttribute categoryAttribute) {
        CategoryAttributeVO vo = new CategoryAttributeVO();
        vo.setFieldKey(categoryAttribute.getFieldKey());
        vo.setFieldName(categoryAttribute.getFieldName());
        vo.setFieldType(categoryAttribute.getFieldType());
        vo.setRequired(Integer.valueOf(1).equals(categoryAttribute.getRequired()));
        vo.setSort(categoryAttribute.getSort() == null ? 0 : categoryAttribute.getSort());
        vo.setOptions(parseOptions(categoryAttribute.getOptions()));
        return vo;
    }

    /** options 是 JSON 数组文本，解析失败不阻断整个接口。 */
    private List<String> parseOptions(String options) {
        if (!StringUtils.hasText(options)) {
            return List.of();
        }
        try {
            return objectMapper.readValue(options, OPTIONS_TYPE);
        } catch (JsonProcessingException e) {
            log.warn("分类属性 options 不是合法 JSON 数组，已按空列表处理: {}", options);
            return List.of();
        }
    }

    private String toOptionsJson(List<String> options) {
        if (options == null || options.isEmpty()) {
            return null;
        }
        try {
            return objectMapper.writeValueAsString(options);
        } catch (JsonProcessingException e) {
            throw new BizException(ResultCodeEnum.PARAM_INVALID, "属性可选值格式不正确");
        }
    }

    private String resolveFileUrl(String fileId) {
        if (!StringUtils.hasText(fileId)) {
            return null;
        }
        FileInfo file = fileInfoMapper.findById(parseId(fileId, "文件 ID"));
        if (file == null) {
            throw new BizException(ResultCodeEnum.NOT_FOUND, "文件不存在");
        }
        return file.getUrl();
    }

    private Long parseId(String id, String label) {
        if (!StringUtils.hasText(id)) {
            throw new BizException(ResultCodeEnum.PARAM_INVALID, label + "不能为空");
        }
        try {
            return Long.valueOf(id.trim());
        } catch (NumberFormatException e) {
            throw new BizException(ResultCodeEnum.PARAM_INVALID, label + "不合法");
        }
    }

    private Long currentUserIdOrNull() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof LoginUser loginUser) {
            try {
                return Long.valueOf(loginUser.userId());
            } catch (NumberFormatException e) {
                return null;
            }
        }
        return null;
    }
}
