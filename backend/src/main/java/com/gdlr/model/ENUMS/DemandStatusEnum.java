package com.gdlr.model.ENUMS;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * 求购需求状态
 */
@RequiredArgsConstructor
@Getter
public enum DemandStatusEnum implements DictEnum<Integer>{
    PENDING(10,"待审核"),
    IN_PROGRESS(20,"进行中"),
    COMPLETED(30,"已完成"),
    CLOSED(40,"已关闭"),
    REJECTED(50,"审核驳回");

    private final Integer code;
    private final String desc;
}
