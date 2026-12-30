package com.gdlr.model.ENUMS;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * 问答状态
 */
@RequiredArgsConstructor
@Getter
public enum QaStatusEnum implements DictEnum<Integer>{
    WAITING(10,"待回复"),
    REPLIED(20,"已回复"),
    CLOSED(30,"已关闭");
    private final Integer code;
    private final String desc;
}
