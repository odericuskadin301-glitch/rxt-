package com.gdlr.model.ENUMS;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * B5xxx 级：专家与问答业务错误码（接口文档 2.8 节表 2-28）。
 */
@Getter
@RequiredArgsConstructor
public enum QaErrorEnum implements DictEnum<String> {
    EXPERT_NOT_FOUND("B5001", "专家不存在"),
    EXPERT_PROFILE_INCOMPLETE("B5002", "专家资料未完善"),
    QA_NOT_FOUND("B5003", "问答不存在"),
    QA_STATUS_NOT_ALLOWED("B5004", "问答状态不允许该操作"),
    QA_NOT_OWNER("B5005", "问答不属于当前用户"),
    QA_HAS_ANSWER("B5006", "该问题已有回复，无法修改");

    private final String code;
    private final String desc;
}
