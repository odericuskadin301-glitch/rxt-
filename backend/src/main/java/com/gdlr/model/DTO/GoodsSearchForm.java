package com.gdlr.model.DTO;

import lombok.Data;

import java.math.BigDecimal;

/**
 * M02-08 商品条件查询参数。
 */
@Data
public class GoodsSearchForm {
    private String keyword;
    private String categoryId;
    private BigDecimal minPrice;
    private BigDecimal maxPrice;
    private String origin;
    private Integer pageNum;
    private Integer pageSize;
}
