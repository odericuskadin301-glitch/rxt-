package com.gdlr.model.ENUMS;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * 预约状态
 */
@Getter
@RequiredArgsConstructor
public enum AppointmentStatusEnum implements DictEnum<Integer>{
    PENDING(10,"待确认"),
    CONFIRMED(20,"已确认"),
    REJECTED(30,"已拒绝"),
    COMPLETED(40,"已完成"),
    CANCELLED(90,"已取消");

    private final Integer code;
    private final String desc;
}
