package com.gdlr.model.ENUMS;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum ResultCodeEnum implements DictEnum<String>{
    SUCCESS("00000", "OK"),
    PARAM_MISSING("A0200", "请求参数缺失"),
    PARAM_INVALID("A0201", "请求参数校验失败"),
    METHOD_NOT_ALLOWED("A0202", "请求方法不支持"),
    UNAUTHORIZED("A0230", "未登录或登录已失效"),
    TOKEN_EXPIRED("A0231", "令牌已过期"),
    CAPTCHA_EXPIRED_OR_INVALID("A0235","验证码过期或错误"),
    ACCOUNT_OR_PASSWORD_ERROR("A0232", "账号或密码错误"),
    ACCOUNT_DISABLED("A0233", "账号已被停用"),
    ACCOUNT_LOCKED("A0234", "账号已锁定"),
    USERNAME_EXISTS("BA001", "用户名已存在"),
    PHONE_REGISTERED("BA002", "手机号已注册"),
    PASSWORD_WEAK("BA004", "密码强度不足"),
    PASSWORD_NOT_MATCH("BA005", "两次输入的密码不一致"),
    FORBIDDEN("A0301", "无操作权限"),
    FORBIDDEN_DATA("A0302", "越权访问他人数据"),
    NOT_FOUND("A0400", "资源不存在"),
    CONFLICT("A0409", "数据状态冲突或重复提交"),
    FILE_INVALID("A0413", "文件类型或大小不符合要求"),
    TOO_MANY_REQUESTS("A0429", "请求频率过高"),
    INTERNAL_ERROR("A0500", "服务器内部错误"),
    SERVICE_UNAVAILABLE("A0503", "服务暂不可用");
    private final String code;
    private final String desc;
}
