package com.gdlr.model.DTO;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * M02-13 发布货源请求体。
 */
@Data
public class GoodsPublishForm {
    @NotBlank(message = "标题不能为空")
    @Size(min = 5, max = 50, message = "标题长度需为 5-50 字")
    private String title;

    @NotBlank(message = "分类 ID 不能为空")
    private String categoryId;

    @NotBlank(message = "封面图文件 ID 不能为空")
    private String coverFileId;

    @Size(max = 9, message = "详情图最多 9 张")
    private List<String> imageFileIds;

    @NotNull(message = "价格不能为空")
    @DecimalMin(value = "0.01", message = "价格必须大于 0")
    @Digits(integer = 10, fraction = 2, message = "价格最多两位小数")
    private BigDecimal price;

    @NotBlank(message = "计价单位不能为空")
    private String unit;

    @NotNull(message = "库存数量不能为空")
    @Min(value = 0, message = "库存数量不能小于 0")
    private Integer stock;

    @NotBlank(message = "产地不能为空")
    private String origin;

    @NotBlank(message = "商品描述不能为空")
    @Size(min = 10, max = 2000, message = "商品描述长度需为 10-2000 字")
    private String description;

    /** 分类扩展属性，键为 fieldKey */
    private Object attributes;

    /** 是否直接提交审核，默认 true */
    private Boolean submit;
}
