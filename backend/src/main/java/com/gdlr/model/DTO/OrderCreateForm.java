package com.gdlr.model.DTO;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

/**
 * M09-01 生成订单请求体。
 */
@Data
public class OrderCreateForm {
    /** CART 购物车、BUY_NOW 立即购买 */
    @NotBlank(message = "下单来源不能为空")
    private String source;

    /** 下单商品；source=CART 时可为空，取购物车勾选项 */
    @Valid
    private List<OrderItemForm> items;

    @NotBlank(message = "收货地址 ID 不能为空")
    private String addressId;

    @Size(max = 200, message = "买家备注最多 200 字")
    private String remark;

    /** 支付方式，默认 1 线下付款 */
    private Integer payType;
}
