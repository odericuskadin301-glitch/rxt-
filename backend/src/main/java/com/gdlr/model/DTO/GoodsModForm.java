package com.gdlr.model.DTO;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * M02-14 修改货源请求体：字段与发布接口一致，未传字段保持不变。
 */
@Data
public class GoodsModForm {
    private String title;
    private String categoryId;
    private String coverFileId;
    private List<String> imageFileIds;
    private BigDecimal price;
    private String unit;
    private Integer stock;
    private String origin;
    private String description;
    private Object attributes;
    private Boolean submit;
}
