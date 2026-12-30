package com.gdlr.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.gdlr.common.api.Result;
import com.gdlr.common.web.ClientIpHolder;
import com.gdlr.model.ENUMS.ResultCodeEnum;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * 未登录或令牌失效时输出 A0230 / A0231。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class RestAuthenticationEntryPoint implements AuthenticationEntryPoint {

    /** JwtAuthenticationFilter 通过该 request attribute 传递精确错误码。 */
    public static final String AUTH_ERROR_CODE_ATTR = "rxt.auth.errorCode";

    private final ObjectMapper objectMapper;

    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response,
                         AuthenticationException authException) throws IOException, ServletException {
        ResultCodeEnum rc = isTokenExpired(request.getAttribute(AUTH_ERROR_CODE_ATTR))
                ? ResultCodeEnum.TOKEN_EXPIRED
                : ResultCodeEnum.UNAUTHORIZED;

        log.warn("auth required: code={} uri={} method={} ip={} requestId={} exception={}",
                rc.getCode(), request.getRequestURI(), request.getMethod(),
                ClientIpHolder.get(), MDC.get("requestId"),
                authException.getClass().getSimpleName());

        SecurityResponseWriter.write(response, objectMapper, Result.fail(rc));
    }

    /**
     * 兼容两种写法：属性里放 {@link ResultCodeEnum} 本身，或放它的错误码字符串。
     */
    private static boolean isTokenExpired(Object marked) {
        return marked == ResultCodeEnum.TOKEN_EXPIRED
                || ResultCodeEnum.TOKEN_EXPIRED.getCode().equals(String.valueOf(marked));
    }

//    private String clientIp(HttpServletRequest request) {
//        String forwarded = request.getHeader("X-Forwarded-For");
//        if (forwarded != null && !forwarded.isEmpty()) {
//            int comma = forwarded.indexOf(',');
//            return comma > 0 ? forwarded.substring(0, comma).trim() : forwarded.trim();
//        }
//        return request.getRemoteAddr();
//    }
}
