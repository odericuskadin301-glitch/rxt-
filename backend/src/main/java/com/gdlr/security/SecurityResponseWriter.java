package com.gdlr.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

@Slf4j
final class SecurityResponseWriter {
    private SecurityResponseWriter(){

    }

    static void write(HttpServletResponse response, ObjectMapper mapper,Object body) throws IOException{
        if(response.isCommitted()){
            log.warn("response already committed, skip security error body");
            return;
        }
        // 依接口规范 2.3：HTTP 200，业务结果看 code
        response.setStatus(HttpServletResponse.SC_OK);//设置响应吗
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);//声明响应内容为json
        mapper.writeValue(response.getOutputStream(), body);//写入响应体
    }
}
