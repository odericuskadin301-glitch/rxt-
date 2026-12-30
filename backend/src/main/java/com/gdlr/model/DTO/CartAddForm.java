package com.gdlr.model.DTO;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * M08-01 加入购物车请求体。
 */
@Data
public class CartAddForm {
    @NotBlank(message = "商品 ID 不能为空")
    private String goodsId;

    @NotNull(message = "数量不能为空")
    @Min(value = 1, message = "数量至少为 1")
    @Max(value = 999, message = "数量最多为 999")
    private Integer quantity;
}
