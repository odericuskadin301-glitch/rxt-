package com.gdlr.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.CredentialsExpiredException;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class JwtTokenProviderTest {

    private static final String SECRET = "argrifund-unit-test-secret-key-0123456789";

    private final ObjectMapper objectMapper = new ObjectMapper();

    private JwtTokenProvider provider(Duration accessTtl) {
        return new JwtTokenProvider(objectMapper, SECRET, accessTtl, Duration.ofDays(7));
    }

    @Test
    void 签发后可以解析出用户与角色() {
        JwtTokenProvider provider = provider(Duration.ofHours(2));

        String token = provider.createAccessToken("1001", "user", null, null);
        JwtTokenProvider.JwtClaims claims = provider.parse(token);

        assertEquals("1001", claims.userId());
        assertEquals("user", claims.role());
        assertEquals(JwtTokenProvider.TYPE_ACCESS, claims.type());
        assertNull(claims.bankId());
        assertNotNull(claims.expiresAt());
    }

    @Test
    void 银行用户的银行ID会写入载荷() {
        JwtTokenProvider provider = provider(Duration.ofHours(2));

        String token = provider.createAccessToken("2002", "bank", null, "88");
        JwtTokenProvider.JwtClaims claims = provider.parse(token);

        assertEquals("88", claims.bankId());
        assertEquals("bank", claims.role());
    }

    @Test
    void 刷新令牌带独立类型() {
        String token = provider(Duration.ofHours(2)).createRefreshToken("1001");

        JwtTokenProvider.JwtClaims claims = provider(Duration.ofHours(2)).parse(token);

        assertEquals(JwtTokenProvider.TYPE_REFRESH, claims.type());
        assertNull(claims.role());
    }

    @Test
    void 载荷被篡改时签名校验失败() {
        JwtTokenProvider provider = provider(Duration.ofHours(2));
        String token = provider.createAccessToken("1001", "user", null, null);
        String[] segments = token.split("\\.");
        char first = segments[1].charAt(0);
        String tampered = segments[0] + "." + (first == 'A' ? 'B' : 'A') + segments[1].substring(1)
                + "." + segments[2];

        assertThrows(BadCredentialsException.class, () -> provider.parse(tampered));
    }

    @Test
    void 令牌过期时抛出CredentialsExpiredException() {
        JwtTokenProvider provider = provider(Duration.ofSeconds(-10));
        String token = provider.createAccessToken("1001", "user", null, null);

        assertThrows(CredentialsExpiredException.class, () -> provider.parse(token));
    }

    @Test
    void 格式非法的令牌被拒绝() {
        JwtTokenProvider provider = provider(Duration.ofHours(2));

        assertThrows(BadCredentialsException.class, () -> provider.parse("not-a-token"));
        assertThrows(BadCredentialsException.class, () -> provider.parse("a.b.c"));
    }

    @Test
    void 密钥过短时启动即失败() {
        assertThrows(IllegalStateException.class,
                () -> new JwtTokenProvider(objectMapper, "too-short", Duration.ofHours(2), Duration.ofDays(7)));
    }
}
