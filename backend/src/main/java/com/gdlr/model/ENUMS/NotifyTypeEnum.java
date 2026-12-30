package com.gdlr.model.ENUMS;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum NotifyTypeEnum implements DictEnum<String>{
    ORDER("order","订单消息"),
    FINANCE("finance","融资消息"),
    QA("qa","问答消息"),
    APPOINTMENT("appointment","预约消息"),
    SYSTEM("system","系统公告");
    private final String code;
    private final String desc;
}
