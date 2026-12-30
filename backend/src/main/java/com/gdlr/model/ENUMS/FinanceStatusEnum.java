package com.gdlr.model.ENUMS;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * 融资状态
 */
@Getter
@RequiredArgsConstructor
public enum FinanceStatusEnum implements DictEnum<Integer>{
    CRAFT(10,"草稿"),
    PENDING(20,"待审核"),
    SUPPLEMENT_MATERIAL(30,"补充材料"),
    APPROVED(40,"审核通过"),
    REJECTED(50,"审核拒绝"),
    LOAN_SUCCESS(60,"已放款"),
    CANCELLED(90,"已撤回");

    private final Integer code;
    private final String desc;
}
