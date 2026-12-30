package com.gdlr.model.DTO;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Data;

/**
 * M08-04 修改购物车项请求体。
 */
@Data
public class CartUpdateForm {
    @Min(value = 1, message = "数量至少为 1")
    @Max(value = 999, message = "数量最多为 999")
    private Integer quantity;

    private Boolean checked;
}
