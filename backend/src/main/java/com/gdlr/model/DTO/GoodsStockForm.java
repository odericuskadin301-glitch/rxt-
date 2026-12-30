package com.gdlr.model.DTO;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * M02-17 调整库存请求体。
 */
@Data
public class GoodsStockForm {
    /** SET 直接设置、INCR 增量调整 */
    @NotBlank(message = "调整方式不能为空")
    private String mode;
    /** 数量；INCR 时可为负数 */
    @NotNull(message = "数量不能为空")
    private Integer quantity;
}
