package com.gdlr.common.config;

import com.github.pagehelper.PageInterceptor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * PageHelper 分页插件配置。
 * <p>项目引入的是 pagehelper 核心包而非 spring-boot-starter，不会自动装配拦截器；
 * 这里把 {@link PageInterceptor} 注册为 Bean，mybatis-spring-boot-starter 会收集所有
 * {@code Interceptor} Bean 并加入 SqlSessionFactory。缺少该 Bean 时
 * {@code PageHelper.startPage} 不生效，分页会退化为全量返回且 PageResult 的 pageSize 失真。
 */
@Configuration
public class PageHelperConfig {

    @Bean
    public PageInterceptor pageInterceptor() {
        return new PageInterceptor();
    }
}
