package com.gdlr.model.ENUMS;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * B2xxx 级：求购需求业务错误码（接口文档 2.8 节表 2-25）。
 */
@Getter
@RequiredArgsConstructor
public enum DemandErrorEnum implements DictEnum<String> {
    DEMAND_NOT_FOUND("B2001", "需求不存在"),
    DEMAND_STATUS_NOT_ALLOWED("B2002", "需求状态不允许该操作"),
    DEMAND_NOT_OWNER("B2003", "需求不属于当前用户");

    private final String code;
    private final String desc;
}
