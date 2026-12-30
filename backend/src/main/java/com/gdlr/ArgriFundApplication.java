package com.gdlr;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.security.servlet.UserDetailsServiceAutoConfiguration;

/**
 * 纯 JWT 认证，不需要 Spring Boot 默认生成的内存用户（否则每次启动都会打印随机密码）。
 */
@SpringBootApplication(exclude = UserDetailsServiceAutoConfiguration.class)
public class ArgriFundApplication {
    public static void main(String[] args) {
        SpringApplication.run(ArgriFundApplication.class,args);
    }
}
