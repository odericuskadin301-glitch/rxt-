package com.gdlr.model.DTO;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * M02-16 上架/下架请求体。
 */
@Data
public class GoodsStatusForm {
    @NotNull(message = "商品状态不能为空")
    private Integer goodsStatus;
}
