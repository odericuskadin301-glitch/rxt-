package com.gdlr.security;

import jakarta.servlet.DispatcherType;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * 安全过滤链。
 * <p>接口文档 2.2：无状态 JWT 认证；{@link JwtAuthenticationFilter} 解析访问令牌，
 * 认证失败由 {@link RestAuthenticationEntryPoint} 输出 A0230 / A0231，
 * 权限不足由 {@link RestAccessDeniedHandler} 输出 A0301。
 * <p>这里只做 URL 级别的粗粒度控制，文档第 5 章中"登录用户本人 / EXPERT / ADMIN"的细粒度规则
 * 由 Controller 上的 {@code @PreAuthorize} + 业务层数据隔离完成。
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final RestAuthenticationEntryPoint authenticationEntryPoint;
    private final RestAccessDeniedHandler accessDeniedHandler;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                // 纯 token 认证，不使用 session，也不需要 CSRF 令牌
                .csrf(AbstractHttpConfigurer::disable)
                .cors(Customizer.withDefaults())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .exceptionHandling(handler -> handler
                        .authenticationEntryPoint(authenticationEntryPoint)
                        .accessDeniedHandler(accessDeniedHandler))
                .authorizeHttpRequests(auth -> auth
                        // 404/500 会再次以 ERROR 分发进入过滤链，放行否则错误响应会被改写成 A0230
                        .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
                        // M01 认证与账户：注册、登录、验证码、刷新令牌均匿名
                        .requestMatchers("/api/auth/**").permitAll()
                        // 上传的文件静态访问
                        .requestMatchers("/uploads/**").permitAll()
                        // /api/experts/me 属于 EXPERT 本人资料，必须排在下面的 GET 白名单之前
                        .requestMatchers("/api/experts/me", "/api/experts/me/**").authenticated()
                        // 文档第 4 章标注"匿名"的浏览类接口，全部是 GET
                        .requestMatchers(HttpMethod.GET,
                                "/api/categories/tree",
                                "/api/categories/*/attributes",
                                "/api/goods/page", "/api/goods/search", "/api/goods/recommend",
                                "/api/goods/*",
                                "/api/demands/page", "/api/demands/search", "/api/demands/recommend",
                                "/api/demands/*",
                                "/api/knowledges/page", "/api/knowledges/search", "/api/knowledges/recommend",
                                "/api/knowledges/categories", "/api/knowledges/*",
                                "/api/experts/page", "/api/experts/search", "/api/experts/fields",
                                "/api/experts/*",
                                "/api/comments",
                                "/api/qa/page", "/api/qa/search", "/api/qa/*",
                                "/api/banks/**",
                                "/api/home", "/api/banners/**", "/api/search").permitAll()
                        // 平台管理与银行工作台
                        .requestMatchers("/api/admin/**").hasRole("ADMIN")
                        .requestMatchers("/api/bank/**").hasAnyRole("ADMIN", "BANK")
                        .requestMatchers("/hello", "/db-test", "/redis-test").permitAll()
                        .anyRequest().authenticated())
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }
    @Bean
    public PasswordEncoder passwordEncoder(){
        return new BCryptPasswordEncoder();
    }
}
