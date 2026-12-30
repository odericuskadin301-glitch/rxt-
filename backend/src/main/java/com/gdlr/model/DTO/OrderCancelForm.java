package com.gdlr.model.DTO;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * M09-06 取消订单请求体。
 */
@Data
public class OrderCancelForm {
    @NotBlank(message = "取消原因不能为空")
    @Size(max = 200, message = "取消原因最多 200 字")
    private String reason;
}
