package com.gdlr.model.ENUMS;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * B7xxx 级：购物车业务错误码（接口文档 2.8 节表 2-30）。
 */
@Getter
@RequiredArgsConstructor
public enum CartErrorEnum implements DictEnum<String> {
    CART_ITEM_NOT_FOUND("B7001", "购物车商品不存在"),
    GOODS_OFF_SALE_FOR_CART("B7002", "商品已下架，无法加入购物车"),
    CART_QUANTITY_EXCEED_STOCK("B7003", "购物车商品数量超出库存"),
    CART_ITEM_NOT_OWNER("B7004", "购物车项不属于当前用户");

    private final String code;
    private final String desc;
}
