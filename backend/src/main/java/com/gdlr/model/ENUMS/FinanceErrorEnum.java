package com.gdlr.model.ENUMS;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * B9xxx / BBxxx 级：融资服务错误码（接口文档 2.8 节表 2-32、2-33）。
 */
@Getter
@RequiredArgsConstructor
public enum FinanceErrorEnum implements DictEnum<String> {
    FINANCE_NOT_FOUND("B9001", "融资申请不存在"),
    FINANCE_STATUS_NOT_ALLOWED("B9002", "融资状态不允许该操作"),
    FINANCE_NOT_OWNER("B9003", "融资申请不属于当前用户"),
    AMOUNT_OUT_OF_RANGE("B9004", "申请金额超出产品范围"),
    MATERIAL_MISSING("B9005", "必备材料未上传"),
    ACCEPTED_BY_OTHER_BANK("B9006", "该融资申请已由其他银行受理"),
    AUDIT_OPINION_REQUIRED("B9007", "审核意见不能为空"),
    BANK_NOT_FOUND("BB001", "银行不存在"),
    BANK_ACCOUNT_EXISTS("BB002", "银行账号已存在"),
    BANK_PROFILE_INCOMPLETE("BB003", "银行资料未完善"),
    NO_MATCH_RESULT("BB004", "暂无可匹配的融资申请");

    private final String code;
    private final String desc;
}
