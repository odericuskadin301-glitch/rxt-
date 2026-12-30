package com.gdlr.model.ENUMS;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * B1xxx 级：商品与货源业务错误码（接口文档 2.8 节表 2-24）。
 */
@Getter
@RequiredArgsConstructor
public enum GoodsErrorEnum implements DictEnum<String> {
    GOODS_NOT_FOUND("B1001", "商品不存在"),
    GOODS_STATUS_NOT_ALLOWED("B1002", "商品状态不允许该操作"),
    GOODS_STOCK_NOT_ENOUGH("B1003", "商品库存不足"),
    GOODS_OFF_SALE("B1004", "商品已下架"),
    GOODS_NOT_OWNER("B1005", "商品不属于当前用户"),
    CATEGORY_HAS_GOODS("B1006", "分类下仍存在商品，无法删除"),
    CATEGORY_LEVEL_EXCEEDED("B1007", "分类层级超出限制"),
    GOODS_HAS_UNFINISHED_ORDER("B1008", "商品存在未完成订单，无法删除");

    private final String code;
    private final String desc;
}
