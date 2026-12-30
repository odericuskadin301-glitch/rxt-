package com.gdlr.model.ENUMS;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * 订单状态
 */
@Getter
@RequiredArgsConstructor
public enum OrderStatusEnum implements DictEnum<Integer>{
    PENDING_PAY(10,"待支付"),
    PENDING_SHIP(20,"待发货"),
    PENDING_RECEIVE(30,"待收货"),
    COMPLETED(40,"已完成"),
    CANCELLED(90,"已取消"),
    CLOSED(91,"已关闭");

    private final Integer code;
    private final String desc;
}
