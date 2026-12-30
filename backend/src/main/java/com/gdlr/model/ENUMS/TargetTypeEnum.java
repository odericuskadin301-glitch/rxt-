package com.gdlr.model.ENUMS;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * 目标类型
 */
@Getter
@RequiredArgsConstructor
public enum TargetTypeEnum implements DictEnum<String>{
    GOODS("goods","商品/货源"),
    DEMAND("demand","求购需求"),
    KNOWLEDGE("knowledge","农业知识"),
    QA("qa","专家问答");
    private final String code;
    private final String desc;
}
