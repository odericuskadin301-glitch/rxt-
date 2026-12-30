package com.gdlr.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.gdlr.common.api.Result;
import com.gdlr.model.ENUMS.ResultCodeEnum;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.stream.Collectors;

/**
 * 已登录但无权限时输出 A0301。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class RestAccessDeniedHandler implements AccessDeniedHandler {

    private final ObjectMapper objectMapper;

    @Override
    public void handle(HttpServletRequest request, HttpServletResponse response,
                       AccessDeniedException accessDeniedException) throws IOException, ServletException {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String user = auth == null ? "anonymous" : auth.getName();

        log.warn("access denied: user={} authorities={} uri={} method={} requestId={}",
                user, authorities(auth), request.getRequestURI(), request.getMethod(),
                MDC.get("requestId"));

        SecurityResponseWriter.write(response, objectMapper, Result.fail(ResultCodeEnum.FORBIDDEN));
    }

    private String authorities(Authentication auth) {
        if (auth == null || auth.getAuthorities() == null) {
            return "[]";
        }
        return auth.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.joining(","));
    }
}
