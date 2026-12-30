package com.gdlr.model.ENUMS;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * 知识状态
 */
@Getter
@RequiredArgsConstructor
public enum KnowledgeStatusEnum implements DictEnum<Integer>{
    DRAFT(10,"草稿"),
    PENDING(20,"待审核"),
    PUBLISHED(30,"已发布"),
    OFF_SHELF(40,"已下架"),
    REJECTED(50,"审核驳回");
    private final Integer code;
    private final String desc;
}
