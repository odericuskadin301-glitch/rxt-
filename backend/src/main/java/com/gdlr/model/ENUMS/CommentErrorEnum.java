package com.gdlr.model.ENUMS;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * B4xxx 级：评论业务错误码（接口文档 2.8 节表 2-27）。
 */
@Getter
@RequiredArgsConstructor
public enum CommentErrorEnum implements DictEnum<String> {
    COMMENT_NOT_FOUND("B4001", "评论不存在"),
    COMMENT_NOT_OWNER("B4002", "评论不属于当前用户"),
    COMMENT_TARGET_NOT_FOUND("B4003", "评论目标不存在");

    private final String code;
    private final String desc;
}
