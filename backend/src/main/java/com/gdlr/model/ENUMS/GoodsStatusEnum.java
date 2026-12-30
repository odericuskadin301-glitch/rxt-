package com.gdlr.model.ENUMS;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * 商品状态
 */
@Getter
@RequiredArgsConstructor
public enum GoodsStatusEnum implements DictEnum<Integer>{
    DRAFT(10,"草稿"),
    PENDING(20,"待审核"),
    ON_SALE(30,"已上架"),
    OFF_SALE(40,"已下架"),
    REJECTED(50,"审核驳回");
    private final Integer code;
    private final String desc;
}
