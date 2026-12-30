package com.gdlr.security;

import com.gdlr.common.exception.BizException;
import com.gdlr.model.ENUMS.ResultCodeEnum;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

/**
 * 当前登录用户工具类。
 * <p>登录成功后 {@link JwtAuthenticationFilter} 会把 {@link LoginUser} 写入 SecurityContext，
 * 业务层通过本工具读取，无需重复解析令牌。
 * <p>只能在处理当前请求的线程内使用：{@code @Async}、线程池、定时任务、MQ 消费者中取到的都是匿名，
 * 这类场景请把 userId 作为方法参数显式传入。
 */
public final class SecurityUtils {

    private SecurityUtils() {
    }

    /** 获取当前登录用户，未登录时抛出业务异常。 */
    public static LoginUser currentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof LoginUser loginUser) {
            return loginUser;
        }
        throw new BizException(ResultCodeEnum.UNAUTHORIZED);
    }

    /** 获取当前用户 ID（Long），供数据库查询使用。 */
    public static Long currentUserId() {
        return Long.valueOf(currentUser().userId());
    }
}
