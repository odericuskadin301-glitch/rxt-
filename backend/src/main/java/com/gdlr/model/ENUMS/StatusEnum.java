package com.gdlr.model.ENUMS;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * 账号状态
 */
@Getter
@RequiredArgsConstructor
public enum StatusEnum implements DictEnum<Integer>{
    DISABLED(0,"禁用/停用"),
    ENABLED(1,"正常/启用");
    private final Integer code;
    private final String desc;
}
