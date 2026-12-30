package com.gdlr.security;

import com.gdlr.model.ENUMS.ResultCodeEnum;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.CredentialsExpiredException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;
import java.util.Locale;

/**
 * 解析请求头中的访问令牌，校验通过后把 {@link LoginUser} 与角色权限写入 SecurityContext。
 * <p>令牌缺失不视为错误，交由后续的授权规则决定是否需要登录；
 * 令牌过期或非法时只记录错误码，由 {@link RestAuthenticationEntryPoint} 输出 A0231 / A0230。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final String AUTHORIZATION_HEADER = "Authorization";
    private static final String BEARER_PREFIX = "Bearer ";
    private static final String ROLE_PREFIX = "ROLE_";
    private final StringRedisTemplate stringRedisTemplate;

    private final JwtTokenProvider jwtTokenProvider;

    private final TokenRevocationService tokenRevocationService;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String token = resolveToken(request);
        if (token != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            try {
                JwtTokenProvider.JwtClaims claims = jwtTokenProvider.parse(token);
                if (JwtTokenProvider.TYPE_ACCESS.equals(claims.type())) {
                    if (tokenRevocationService.isDisabled(claims.userId())
                            || tokenRevocationService.isRevoked(claims.userId(), claims.issuedAt())) {
                        //账号已禁用/删除，或令牌签发于改密之前，令牌立即失效
                        request.setAttribute(RestAuthenticationEntryPoint.AUTH_ERROR_CODE_ATTR, ResultCodeEnum.UNAUTHORIZED);
                    } else if(stringRedisTemplate.hasKey("jwt:blacklist:" + claims.jti())){
                        //过期，按匿名处理
                        request.setAttribute(RestAuthenticationEntryPoint.AUTH_ERROR_CODE_ATTR,ResultCodeEnum.UNAUTHORIZED);
                    }else{
                        authenticate(request, claims);
                    }
                } else {
                    log.debug("忽略非访问令牌: typ={} uri={}", claims.type(), request.getRequestURI());
                }
            } catch (CredentialsExpiredException e) {
                request.setAttribute(RestAuthenticationEntryPoint.AUTH_ERROR_CODE_ATTR, ResultCodeEnum.TOKEN_EXPIRED);
                log.debug("访问令牌已过期: uri={}", request.getRequestURI());
            } catch (BadCredentialsException e) {
                request.setAttribute(RestAuthenticationEntryPoint.AUTH_ERROR_CODE_ATTR, ResultCodeEnum.UNAUTHORIZED);
                log.debug("访问令牌非法: uri={} reason={}", request.getRequestURI(), e.getMessage());
            }
        }
        filterChain.doFilter(request, response);
    }

    private void authenticate(HttpServletRequest request, JwtTokenProvider.JwtClaims claims) {
        List<SimpleGrantedAuthority> authorities = StringUtils.hasText(claims.role())
                ? List.of(new SimpleGrantedAuthority(ROLE_PREFIX + claims.role().toUpperCase(Locale.ROOT)))
                : List.of();
        LoginUser principal = new LoginUser(claims.userId(), claims.role(),claims.expertId(), claims.bankId());
        UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken(principal, null, authorities);
        authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
        SecurityContextHolder.getContext().setAuthentication(authentication);
    }

    private String resolveToken(HttpServletRequest request) {
        String header = request.getHeader(AUTHORIZATION_HEADER);
        if (!StringUtils.hasText(header)
                || !header.regionMatches(true, 0, BEARER_PREFIX, 0, BEARER_PREFIX.length())) {
            return null;
        }
        String token = header.substring(BEARER_PREFIX.length()).trim();
        return StringUtils.hasText(token) ? token : null;
    }
}
