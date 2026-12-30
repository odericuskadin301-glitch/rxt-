package com.gdlr.model.DTO;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 下单商品项。
 */
@Data
public class OrderItemForm {
    @NotBlank(message = "商品 ID 不能为空")
    private String goodsId;

    @NotNull(message = "数量不能为空")
    @Min(value = 1, message = "数量至少为 1")
    private Integer quantity;

    /** 期望单价；传入时用于校验价格是否变动 */
    private BigDecimal price;
}
