package com.gdlr.security;

import java.security.Principal;

/**
 * 认证通过后放入 SecurityContext 的登录用户信息。
 * <p>对应接口文档 2.2：从令牌解析出的用户 ID、角色、银行 ID 写入请求上下文，业务层据此做数据隔离。
 * <p>实现 {@link Principal} 是为了让 {@code Authentication#getName()} 直接返回用户 ID。
 *
 * @param userId 用户 ID（令牌 sub）
 * @param role   角色码，见 {@code RoleEnum}
 * @param bankId 银行 ID，仅银行用户有值，其余为 null
 */
public record LoginUser(String userId, String role,String expertId, String bankId) implements Principal {

    @Override
    public String getName() {
        return userId;
    }
}
