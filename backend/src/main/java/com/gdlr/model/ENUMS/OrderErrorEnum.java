package com.gdlr.model.ENUMS;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * B8xxx 级：订单业务错误码（接口文档 2.8 节表 2-31）。
 */
@Getter
@RequiredArgsConstructor
public enum OrderErrorEnum implements DictEnum<String> {
    ORDER_NOT_FOUND("B8001", "订单不存在"),
    ORDER_STATUS_NOT_ALLOWED("B8002", "订单状态不允许该操作"),
    ORDER_NOT_OWNER("B8003", "订单不属于当前用户"),
    CART_EMPTY("B8004", "购物车为空"),
    ADDRESS_INVALID("B8005", "收货地址不存在或不属于当前用户"),
    PRICE_CHANGED("B8006", "商品价格已变动，请重新确认"),
    STOCK_NOT_ENOUGH("B8007", "商品库存不足，下单失败");

    private final String code;
    private final String desc;
}
