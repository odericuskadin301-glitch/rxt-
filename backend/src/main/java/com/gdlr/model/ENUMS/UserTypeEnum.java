package com.gdlr.model.ENUMS;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * 用户类型
 */
@RequiredArgsConstructor
@Getter
public enum UserTypeEnum implements DictEnum<String>{
    FARMER("FARMER","农户"),
    BUYER("BUYER","采购方"),
    CONSUMER("CONSUMER","普通买家");
    private final String code;
    private final String desc;
}
