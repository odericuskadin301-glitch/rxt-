package com.gdlr.common.web;

import com.gdlr.service.OperationLogService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.Locale;

/**
 * M12-14 操作日志拦截器：对所有非 GET 的 /api 请求落一条审计日志。
 * <p>只记录接口、方法、操作人、耗时与结果，不保存请求参数，避免敏感信息落库。
 */
@Component
@RequiredArgsConstructor
public class OperationLogInterceptor implements HandlerInterceptor {

    /** 业务异常时由 {@code GlobalExceptionHandler} 写入的错误信息 */
    public static final String ERROR_ATTRIBUTE = "op.log.error";
    private static final String START_ATTRIBUTE = "op.log.start";

    private final OperationLogService operationLogService;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        request.setAttribute(START_ATTRIBUTE, System.currentTimeMillis());
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response,
                                Object handler, Exception ex) {
        String method = request.getMethod();
        if (isReadOnly(method)) {
            return;
        }
        String path = request.getRequestURI();
        if (!path.startsWith("/api/")) {
            return;
        }

        Object start = request.getAttribute(START_ATTRIBUTE);
        long costMs = start instanceof Long begin ? System.currentTimeMillis() - begin : 0L;

        String error = (String) request.getAttribute(ERROR_ATTRIBUTE);
        if (error == null && ex != null) {
            error = ex.getMessage();
        }
        if (error == null && response.getStatus() >= 400) {
            error = "HTTP " + response.getStatus();
        }
        String result = error == null ? "SUCCESS" : "FAIL";
        operationLogService.record(operation(method, path), method, path, costMs, result, error);
    }

    private boolean isReadOnly(String method) {
        return "GET".equalsIgnoreCase(method) || "HEAD".equalsIgnoreCase(method)
                || "OPTIONS".equalsIgnoreCase(method);
    }

    private String operation(String method, String path) {
        if (path.startsWith("/api/auth/login")) {
            return "LOGIN";
        }
        if (path.startsWith("/api/auth/logout")) {
            return "LOGOUT";
        }
        return switch (method.toUpperCase(Locale.ROOT)) {
            case "POST" -> "CREATE";
            case "PUT", "PATCH" -> "UPDATE";
            case "DELETE" -> "DELETE";
            default -> method.toUpperCase(Locale.ROOT);
        };
    }
}
