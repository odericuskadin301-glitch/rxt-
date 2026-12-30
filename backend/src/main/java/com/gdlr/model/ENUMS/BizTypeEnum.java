package com.gdlr.model.ENUMS;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * 文件业务类型
 */
@Getter
@RequiredArgsConstructor
public enum BizTypeEnum implements DictEnum<String>{
    GOODS("goods","商品图片"),
    KNOWLEDGE("knowledge","知识配图"),
    QA("qa","问答图片"),
    FINANCE("finance","融资材料"),
    AVATAR("avatar","用户头像"),
    OTHER("order","其他");
    private final String code;
    private final String desc;
}
