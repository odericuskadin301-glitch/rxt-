package com.gdlr.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;

/**
 * 令牌吊销：
 * <ul>
 *   <li>账号被禁用或删除时，标记“该用户已禁用”，其所有已签发令牌立即失效；
 *       启用账号时移除标记，令牌恢复正常。</li>
 *   <li>修改密码、重置密码、变更角色时，记录“该用户在某时刻之前签发的令牌作废”，
 *       旧令牌失效但用户重新登录后签发的新令牌仍然可用。</li>
 * </ul>
 */
@Service
public class TokenRevocationService {

    private static final String DISABLED_PREFIX = "jwt:disabled:";
    private static final String REVOKED_BEFORE_PREFIX = "jwt:revoked-before:";

    private final StringRedisTemplate stringRedisTemplate;
    private final Duration refreshTokenTtl;

    public TokenRevocationService(StringRedisTemplate stringRedisTemplate,
                                  @Value("${app.jwt.refresh-token-ttl:7d}") Duration refreshTokenTtl) {
        this.stringRedisTemplate = stringRedisTemplate;
        this.refreshTokenTtl = refreshTokenTtl;
    }

    /** 标记用户已禁用，其后所有请求按未登录处理。 */
    public void disable(Long userId) {
        if (userId != null) {
            stringRedisTemplate.opsForValue().set(DISABLED_PREFIX + userId, "1");
        }
    }

    /** 解除禁用标记。 */
    public void enable(Long userId) {
        if (userId != null) {
            stringRedisTemplate.delete(DISABLED_PREFIX + userId);
        }
    }

    public boolean isDisabled(String userId) {
        return Boolean.TRUE.equals(stringRedisTemplate.hasKey(DISABLED_PREFIX + userId));
    }

    /** 吊销该用户此刻之前签发的令牌；重新登录后签发的新令牌不受影响。 */
    public void revokeIssuedBefore(Long userId) {
        if (userId != null) {
            stringRedisTemplate.opsForValue().set(REVOKED_BEFORE_PREFIX + userId,
                    String.valueOf(Instant.now().getEpochSecond()), refreshTokenTtl);
        }
    }

    /** 判断某枚令牌是否因签发时间早于吊销时间而失效。 */
    public boolean isRevoked(String userId, Instant issuedAt) {
        if (userId == null || issuedAt == null) {
            return false;
        }
        String revokedBefore = stringRedisTemplate.opsForValue().get(REVOKED_BEFORE_PREFIX + userId);
        if (revokedBefore == null) {
            return false;
        }
        try {
            return issuedAt.getEpochSecond() < Long.parseLong(revokedBefore);
        } catch (NumberFormatException e) {
            return false;
        }
    }
}
