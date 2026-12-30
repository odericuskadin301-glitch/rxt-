package com.gdlr.common.web;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.MDC;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.UUID;

/**
 * 生成requestId并写入MDC中
 */

@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class RequestIdFilter extends OncePerRequestFilter {
    private static final String HEADER = "x-request-id";

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        String requestId = request.getHeader(HEADER);
        if(!StringUtils.hasText(requestId)){
            requestId = UUID.randomUUID().toString().replace("-","");
        }
        MDC.put("requestId",requestId);
        String clientIp = ClientIpUtils.resolve(request);
        MDC.put("clientIp",clientIp);
        ClientIpHolder.set(clientIp);
        response.setHeader(HEADER,requestId);
        try{
            filterChain.doFilter(request,response);
        }finally {
            MDC.remove("requestId");
            MDC.remove("clientIp");
            ClientIpHolder.clear();
        }
    }
}
