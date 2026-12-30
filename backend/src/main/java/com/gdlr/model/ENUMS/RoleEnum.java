package com.gdlr.model.ENUMS;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * 用于权限控制，接口中的“权限”一栏即指该角色码。
 */
@RequiredArgsConstructor
@Getter
public enum RoleEnum implements DictEnum<String>{
    USER("USER","普通用户"),
    EXPERT("EXPERT","农业专家"),
    BANK("BANK","银行用户"),
    ADMIN("ADMIN","平台管理员");
    private final String code;
    private final String desc;
}
