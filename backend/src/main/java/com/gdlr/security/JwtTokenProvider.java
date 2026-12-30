package com.gdlr.security;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.CredentialsExpiredException;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

/**
 * HS256 令牌的签发与校验，只依赖 JDK 自带的 JCA，不引入第三方 JWT 库。
 * <p>载荷约定（接口文档 2.2 / 5.1）：
 * <ul>
 *   <li>{@code sub} 用户 ID</li>
 *   <li>{@code role} 角色码，对应 {@code RoleEnum}</li>
 *   <li>{@code bankId} 银行 ID，仅银行用户携带</li>
 *   <li>{@code typ} 令牌类型：access（访问令牌，2 小时）/ refresh（刷新令牌，7 天）</li>
 *   <li>{@code iat} / {@code exp} 签发与过期时间（秒）</li>
 * </ul>
 * 密钥与有效期通过 {@code app.jwt.*} 配置，生产环境请用环境变量 JWT_SECRET 覆盖。
 */
@Component
public class JwtTokenProvider {

    /** 访问令牌类型，用于与刷新令牌区分。 */
    public static final String TYPE_ACCESS = "access";
    /** 刷新令牌类型，仅用于 /api/auth/refresh。 */
    public static final String TYPE_REFRESH = "refresh";

    private static final String HMAC_SHA256 = "HmacSHA256";
    private static final String JWT_HEADER = "{\"alg\":\"HS256\",\"typ\":\"JWT\"}";
    private static final String HEADER_SEGMENT = Base64.getUrlEncoder().withoutPadding()
            .encodeToString(JWT_HEADER.getBytes(StandardCharsets.UTF_8));
    private static final Base64.Encoder BASE64_ENCODER = Base64.getUrlEncoder().withoutPadding();
    private static final Base64.Decoder BASE64_DECODER = Base64.getUrlDecoder();
    private static final TypeReference<Map<String, Object>> CLAIMS_TYPE = new TypeReference<>() {
    };
    /** HS256 要求密钥不少于 256 位，这里按 UTF-8 字节数校验。 */
    private static final int MIN_SECRET_BYTES = 32;

    private final ObjectMapper objectMapper;
    private final byte[] secret;
    private final Duration accessTokenTtl;
    private final Duration refreshTokenTtl;

    public JwtTokenProvider(ObjectMapper objectMapper,
                            @Value("${app.jwt.secret}") String secret,
                            @Value("${app.jwt.access-token-ttl:2h}") Duration accessTokenTtl,
                            @Value("${app.jwt.refresh-token-ttl:7d}") Duration refreshTokenTtl) {
        if (!StringUtils.hasText(secret) || secret.getBytes(StandardCharsets.UTF_8).length < MIN_SECRET_BYTES) {
            throw new IllegalStateException(
                    "app.jwt.secret 未配置或长度不足 " + MIN_SECRET_BYTES + " 字节，HS256 需要 256 位密钥");
        }
        this.objectMapper = objectMapper;
        this.secret = secret.getBytes(StandardCharsets.UTF_8);
        this.accessTokenTtl = accessTokenTtl;
        this.refreshTokenTtl = refreshTokenTtl;
    }

    /**
     * 签发访问令牌。
     *
     * @param userId 用户 ID，不能为空
     * @param role   角色码，为空时不写入载荷
     * @param bankId 银行 ID，为空时不写入载荷
     */
    public String createAccessToken(String userId, String role,String expertId, String bankId) {
        requireText(userId, "userId");
        Map<String, Object> claims = new LinkedHashMap<>();
        claims.put("sub", userId);
        claims.put("typ", TYPE_ACCESS);
        claims.put("jti", UUID.randomUUID().toString().replace("-",""));
        if (StringUtils.hasText(role)) {
            claims.put("role", role);
        }
        if(StringUtils.hasText(expertId)){
            claims.put("expertId",expertId);
        }
        if (StringUtils.hasText(bankId)) {
            claims.put("bankId", bankId);
        }
        return create(claims, accessTokenTtl);
    }

    /**
     * 签发刷新令牌，只携带用户 ID，不能用于访问业务接口。
     *
     * @param userId 用户 ID，不能为空
     */
    public String createRefreshToken(String userId) {
        requireText(userId, "userId");
        Map<String, Object> claims = new LinkedHashMap<>();
        claims.put("sub", userId);
        claims.put("typ", TYPE_REFRESH);
        claims.put("jti",UUID.randomUUID().toString().replace("-",""));
        return create(claims, refreshTokenTtl);
    }

    /**
     * 校验签名与有效期并解析载荷。
     *
     * @throws CredentialsExpiredException 令牌已过期
     * @throws BadCredentialsException     格式、编码、签名不合法或缺少必要声明
     */
    public JwtClaims parse(String token) {
        String[] segments = token.split("\\.");
        if (segments.length != 3) {
            throw new BadCredentialsException("令牌格式不正确");
        }
        byte[] signature;
        byte[] payload;
        try {
            signature = BASE64_DECODER.decode(segments[2]);
            payload = BASE64_DECODER.decode(segments[1]);
        } catch (IllegalArgumentException e) {
            throw new BadCredentialsException("令牌编码不正确");
        }
        // 常量时间比较，避免签名被逐字节猜测
        if (!MessageDigest.isEqual(sign(segments[0] + "." + segments[1]), signature)) {
            throw new BadCredentialsException("令牌签名校验失败");
        }

        Map<String, Object> claims = readClaims(payload);
        String subject = text(claims, "sub");
        if (!StringUtils.hasText(subject)) {
            throw new BadCredentialsException("令牌缺少用户标识");
        }
        long expiresAt = number(claims, "exp", -1L);
        if (expiresAt < 0) {
            throw new BadCredentialsException("令牌缺少有效期");
        }
        if (Instant.now().getEpochSecond() >= expiresAt) {
            throw new CredentialsExpiredException("令牌已过期");
        }
        return new JwtClaims(subject, text(claims, "role"),text(claims,"expertId"), text(claims,"bankId"),
                text(claims, "typ"),text(claims,"jti"),
                Instant.ofEpochSecond(number(claims, "iat", 0L)),
                Instant.ofEpochSecond(expiresAt));
    }

    private String create(Map<String, Object> claims, Duration ttl) {
        Instant now = Instant.now();
        claims.put("iat", now.getEpochSecond());
        claims.put("exp", now.plus(ttl).getEpochSecond());
        String payloadSegment = BASE64_ENCODER.encodeToString(writeJson(claims));
        String signingInput = HEADER_SEGMENT + "." + payloadSegment;
        return signingInput + "." + BASE64_ENCODER.encodeToString(sign(signingInput));
    }

    private byte[] sign(String signingInput) {
        try {
            Mac mac = Mac.getInstance(HMAC_SHA256);
            mac.init(new SecretKeySpec(secret, HMAC_SHA256));
            return mac.doFinal(signingInput.getBytes(StandardCharsets.UTF_8));
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("计算 JWT 签名失败", e);
        }
    }

    private byte[] writeJson(Map<String, Object> claims) {
        try {
            return objectMapper.writeValueAsBytes(claims);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("序列化 JWT 载荷失败", e);
        }
    }

    private Map<String, Object> readClaims(byte[] payload) {
        try {
            return objectMapper.readValue(payload, CLAIMS_TYPE);
        } catch (IOException e) {
            throw new BadCredentialsException("令牌载荷不是合法 JSON");
        }
    }

    private static String text(Map<String, Object> claims, String key) {
        Object value = claims.get(key);
        return value == null ? null : String.valueOf(value);
    }

    private static long number(Map<String, Object> claims, String key, long defaultValue) {
        Object value = claims.get(key);
        return value instanceof Number number ? number.longValue() : defaultValue;
    }

    private static void requireText(String value, String name) {
        if (!StringUtils.hasText(value)) {
            throw new IllegalArgumentException(name + " 不能为空");
        }
    }

    public long getAccessTokenTtlSeconds() {
        return accessTokenTtl.toSeconds();
    }

    /**
     * 令牌载荷。
     *
     * @param userId    用户 ID
     * @param role      角色码，刷新令牌为 null
     * @param bankId    银行 ID，仅银行用户有值
     * @param type      令牌类型，见 {@link #TYPE_ACCESS} / {@link #TYPE_REFRESH}
     * @param issuedAt  签发时间
     * @param expiresAt 过期时间
     */
    public record JwtClaims(String userId, String role,String expertId, String bankId, String type,String jti,
                            Instant issuedAt, Instant expiresAt) {

    }
}
