package com.gdlr.model.ENUMS;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * B6xxx 级：专家预约业务错误码（接口文档 2.8 节表 2-29）。
 */
@Getter
@RequiredArgsConstructor
public enum AppointmentErrorEnum implements DictEnum<String> {
    APPOINTMENT_NOT_FOUND("B6001", "预约不存在"),
    APPOINTMENT_STATUS_NOT_ALLOWED("B6002", "预约状态不允许该操作"),
    APPOINTMENT_SLOT_OCCUPIED("B6003", "预约时段已被占用"),
    APPOINTMENT_TIME_UNAVAILABLE("B6004", "预约时间不可用"),
    APPOINTMENT_NOT_OWNER("B6005", "预约不属于当前用户");

    private final String code;
    private final String desc;
}
