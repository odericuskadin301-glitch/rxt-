package com.gdlr.service;

/**
 * M12-14 操作日志写入：由 {@code OperationLogInterceptor} 在写操作完成后调用。
 */
public interface OperationLogService {

    /**
     * 记录一次写操作，操作人取自当前登录上下文，取不到时记为匿名。
     *
     * @param operation 操作类型，如 CREATE / UPDATE / DELETE / LOGIN
     * @param method    请求方法
     * @param path      接口路径
     * @param costMs    耗时（毫秒）
     * @param result    结果：SUCCESS / FAIL
     * @param errorMsg  失败原因
     */
    void record(String operation, String method, String path, long costMs, String result, String errorMsg);
}
