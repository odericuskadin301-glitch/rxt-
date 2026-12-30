package com.gdlr.model.DTO;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;

/**
 * M03-07 发布求购需求请求体。
 */
@Data
public class DemandPublishForm {
    @NotBlank(message = "需求标题不能为空")
    @Size(min = 5, max = 50, message = "需求标题长度需为 5-50 字")
    private String title;

    @NotBlank(message = "品类 ID 不能为空")
    private String categoryId;

    @NotNull(message = "求购数量不能为空")
    @DecimalMin(value = "0.01", message = "求购数量必须大于 0")
    private BigDecimal quantity;

    @NotBlank(message = "数量单位不能为空")
    private String unit;

    /** 期望单价，不传表示面议 */
    private BigDecimal expectPrice;

    @NotBlank(message = "期望交付日期不能为空")
    private String deliveryDate;

    @NotBlank(message = "交付省份不能为空")
    private String province;

    @NotBlank(message = "交付城市不能为空")
    private String city;

    @NotBlank(message = "详细要求不能为空")
    @Size(min = 10, max = 1000, message = "详细要求长度需为 10-1000 字")
    private String description;

    @NotBlank(message = "联系人不能为空")
    private String contactName;

    @NotBlank(message = "联系电话不能为空")
    private String contactPhone;
}
