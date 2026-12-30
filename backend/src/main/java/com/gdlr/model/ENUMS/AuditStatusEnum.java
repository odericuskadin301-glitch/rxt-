package com.gdlr.model.ENUMS;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * 审核结果
 */
@Getter
@RequiredArgsConstructor
public enum AuditStatusEnum implements DictEnum<Integer>{
    PENDING(0,"待审核"),
    APPROVED(1,"审核通过"),
    REJECTED(2,"审核驳回");
    private final Integer code;
    private final String desc;
}
