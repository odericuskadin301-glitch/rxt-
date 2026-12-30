package com.gdlr.model.DTO;

import lombok.Data;

import java.math.BigDecimal;

/**
 * M03-08 修改求购需求请求体：字段与发布接口一致，未传字段保持不变。
 */
@Data
public class DemandModForm {
    private String title;
    private String categoryId;
    private BigDecimal quantity;
    private String unit;
    private BigDecimal expectPrice;
    private String deliveryDate;
    private String province;
    private String city;
    private String description;
    private String contactName;
    private String contactPhone;
}
