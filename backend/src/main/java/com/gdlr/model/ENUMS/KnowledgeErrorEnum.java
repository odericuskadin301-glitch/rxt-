package com.gdlr.model.ENUMS;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * B3xxx 级：农业知识业务错误码（接口文档 2.8 节表 2-26）。
 */
@Getter
@RequiredArgsConstructor
public enum KnowledgeErrorEnum implements DictEnum<String> {
    KNOWLEDGE_NOT_FOUND("B3001", "知识不存在"),
    KNOWLEDGE_STATUS_NOT_ALLOWED("B3002", "知识状态不允许该操作"),
    KNOWLEDGE_NOT_OWNER("B3003", "知识不属于当前用户");

    private final String code;
    private final String desc;
}
