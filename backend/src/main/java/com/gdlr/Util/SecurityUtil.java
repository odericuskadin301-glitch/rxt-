package com.gdlr.Util;

import com.gdlr.common.exception.BizException;
import com.gdlr.model.ENUMS.ResultCodeEnum;
import com.gdlr.security.LoginUser;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

public final class SecurityUtil {
    private SecurityUtil(){}

    /** 获取当前登录用户，未登录时抛出业务异常。 */
    public static LoginUser currentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof LoginUser loginUser) {
            return loginUser;
        }
        throw new BizException(ResultCodeEnum.UNAUTHORIZED.getCode(), "未登录或登录已失效");
    }

    /** 获取当前用户 ID（Long），供数据库查询使用。 */
    public static Long currentUserId() {
        return Long.valueOf(currentUser().userId());
    }
}
