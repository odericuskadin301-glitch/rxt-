package com.gdlr.service.impl;

import com.gdlr.Util.EnumUtil;
import com.gdlr.Util.IdGenerator;
import com.gdlr.Util.UserUtil;
import com.gdlr.common.exception.BizException;
import com.gdlr.common.web.ClientIpHolder;
import com.gdlr.mapper.UserMapper;
import com.gdlr.model.DTO.*;
import com.gdlr.model.ENUMS.ResultCodeEnum;
import com.gdlr.model.ENUMS.RoleEnum;
import com.gdlr.model.ENUMS.StatusEnum;
import com.gdlr.model.ENUMS.UserTypeEnum;
import com.gdlr.model.VO.CaptchaVO;
import com.gdlr.model.VO.LoginVO;
import com.gdlr.model.VO.UserVO;
import com.gdlr.model.entity.User;
import com.gdlr.security.JwtTokenProvider;
import com.gdlr.security.TokenRevocationService;
import com.gdlr.service.AuthService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.CredentialsExpiredException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Base64;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserMapper userMapper;
    private final JwtTokenProvider jwtTokenProvider;
    private final PasswordEncoder passwordEncoder;
    private final StringRedisTemplate redisTemplate;
    private final IdGenerator idGenerator;
    private final TokenRevocationService tokenRevocationService;
    private final DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");


    @Override
    public CaptchaVO createCaptcha() {
        String chars = "23456789ABCDEFGHJKLMNPQRSTUVWXYZ";
        SecureRandom random = new SecureRandom();
        StringBuilder code = new StringBuilder(4);
        for (int i = 0; i < 4; i++) {
            code.append(chars.charAt(random.nextInt(chars.length())));
        }

        int width = 120, height = 40;
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, width, height);
        g.setFont(new Font("Arial", Font.BOLD, 28));
        for (int i = 0; i < 4; i++) {
            g.setColor(new Color(random.nextInt(180), random.nextInt(180), random.nextInt(180)));
            g.drawString(String.valueOf(code.charAt(i)), 16 + i * 25, 30);
        }
        for (int i = 0; i < 6; i++) {   // 干扰线
            g.setColor(new Color(random.nextInt(180), random.nextInt(180), random.nextInt(180)));
            g.drawLine(random.nextInt(width), random.nextInt(height),
                    random.nextInt(width), random.nextInt(height));
        }
        g.dispose();

        String base64;
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            ImageIO.write(image, "png", out);
            base64 = Base64.getEncoder().encodeToString(out.toByteArray());
        } catch (IOException e) {
            throw new BizException("A0200", "验证码生成失败");
        }

        String captchaKey = UUID.randomUUID().toString().replace("-", "");
        redisTemplate.opsForValue()
                .set("captcha:" + captchaKey, code.toString(), Duration.ofMinutes(5));

        return new CaptchaVO(captchaKey, "data:image/png;base64," + base64, 300);
    }

    @Override
    public LoginVO register(RegisterForm form) {
        //密码校验
        if(!form.getPassword().equals(form.getConfirmPassword())){
            throw new BizException("BA005","两次输入的密码不一样");
        }
        if (!form.getPassword().matches("^(?=.*[A-Za-z])(?=.*\\d).{8,20}$")) {
            throw new BizException("BA004", "密码强度不足：8-20 位且包含字母与数字");
        }
        if (!form.getUsername().matches("^[A-Za-z0-9]{4,20}$")) {
            throw new BizException("A0201", "用户名需为 4-20 位字母或数字");
        }
        //短信验证码，一次性
        String smsKey = "sms:register:" + form.getPhone();
        String expected = redisTemplate.opsForValue().get(smsKey);
        redisTemplate.delete(smsKey);
        if (expected == null || !expected.equals(form.getSmsCode())) {
            throw new BizException("A0235", "验证码错误或已过期");
        }

        //组装
        User user = new User();
        user.setId(idGenerator.nextId());
        user.setUsername(form.getUsername());
        user.setPassword(passwordEncoder.encode(form.getPassword()));   // 存哈希，不存原文
        user.setNickname(StringUtils.hasText(form.getNickname())
                ? form.getNickname() : form.getUsername());             // 昵称默认取用户名
        user.setPhone(form.getPhone());
        user.setUserType(normalizeUserType(form.getUserType()));
        user.setRole(RoleEnum.USER.getCode());
        user.setCreateTime(LocalDateTime.now());
        user.setUpdateTime(LocalDateTime.now());
        user.setStatus(StatusEnum.ENABLED.getCode());

        //插入数据库
        try {
            userMapper.insert(user);
        } catch (DuplicateKeyException e) {
            throw dke(form.getUsername(), form.getPhone());
        }

        //注册即登录
        String uid = String.valueOf(user.getId());
        String access  = jwtTokenProvider.createAccessToken(uid, user.getRole(), null,null);
        String refresh = jwtTokenProvider.createRefreshToken(uid);
        return new LoginVO(access, refresh, "Bearer",
                (int) jwtTokenProvider.getAccessTokenTtlSeconds(), UserUtil.toUserVO(user));
    }

    private BizException dke(String username, String phone) {
        if (userMapper.countByUsername(username) > 0) return new BizException("BA001", "用户名已存在");
        if (userMapper.countByPhone(phone) > 0) return new BizException("BA002", "手机号已注册");
        return new BizException("A0409", "数据冲突，请重试");
    }

    @Override
    public LoginVO login(LoginForm loginForm) {
        //验证码校验
        String key = "captcha:"+loginForm.getCaptchaKey();
        String expected = redisTemplate.opsForValue().get(key);
        redisTemplate.delete(key);
        if(expected == null || !expected.equalsIgnoreCase(loginForm.getCaptchaCode())){
            throw new BizException(ResultCodeEnum.CAPTCHA_EXPIRED_OR_INVALID.getCode(),ResultCodeEnum.CAPTCHA_EXPIRED_OR_INVALID.getDesc());
        }
        //用户验证
        User user = userMapper.findByUsernameOrPhone(loginForm.getUsername());
//        System.out.println(user+"==========================================");
        // 锁定判断放在密码校验之前，避免通过错误码差异探测密码
        if (user != null && user.getLockedUntil() != null && user.getLockedUntil().isAfter(LocalDateTime.now())) {
            long minutes = Duration.between(LocalDateTime.now(), user.getLockedUntil()).toMinutes() + 1;
            throw new BizException(ResultCodeEnum.ACCOUNT_LOCKED.getCode(), "账号已锁定，请 " + minutes + " 分钟后再试");
        }
        if(user == null || !passwordEncoder.matches(loginForm.getPassword(),user.getPassword())){
            if (user != null) {
                userMapper.increaseLoginFail(user.getId());
            }
            throw new BizException(ResultCodeEnum.ACCOUNT_OR_PASSWORD_ERROR.getCode(),ResultCodeEnum.ACCOUNT_OR_PASSWORD_ERROR.getDesc());
        }
        if(!StatusEnum.ENABLED.getCode().equals(user.getStatus())){
            throw new BizException(ResultCodeEnum.ACCOUNT_DISABLED.getCode(),ResultCodeEnum.ACCOUNT_DISABLED.getDesc());
        }

        //令牌签发
        String userId = String.valueOf(user.getId());
        String bankId = (user.getBankId() == null || user.getBankId() == 0L)
                ? null : String.valueOf(user.getBankId());
        String expertId = (user.getExpertId() == null || user.getExpertId() == 0L) ? null : String.valueOf(user.getExpertId());
        String access = jwtTokenProvider.createAccessToken(userId,user.getRole(),expertId,bankId);
        String refresh = jwtTokenProvider.createRefreshToken(userId);

        userMapper.updateLoginInfo(user.getId(), ClientIpHolder.get());
        return new LoginVO(access,refresh,"Bearer",(int) jwtTokenProvider.getAccessTokenTtlSeconds(),UserUtil.toUserVO(user));

    }

    private UserVO toUserVO(User user){
        UserVO vo = new UserVO();
        vo.setId(String.valueOf(user.getId()));
        vo.setUsername(user.getUsername());
        vo.setNickname(user.getNickname());
        vo.setRealName(user.getRealName());
        vo.setAvatarUrl(user.getAvatarUrl());
        vo.setPhone(user.getPhone());
        vo.setEmail(user.getEmail());
        vo.setRole(user.getRole());
        vo.setRoleName(EnumUtil.fromCode(RoleEnum.class,user.getRole()).map(RoleEnum::getDesc).orElse(user.getRole()));
        vo.setUserType(user.getUserType());
        vo.setGender(user.getGender());
        vo.setStatus(user.getStatus());
        vo.setExpertId(user.getExpertId() == null ? null : user.getExpertId().toString());
        vo.setBankId(user.getBankId() == null || user.getBankId() == 0L ? null : user.getBankId().toString());
        vo.setCreatedAt(user.getCreateTime().format(dateTimeFormatter));
        vo.setLastLoginAt(user.getLastLoginAt() == null ? null : user.getLastLoginAt().format(dateTimeFormatter));
        return vo;
    }

    @Override
    public LoginVO refreshToken(RefreshTokenForm refreshToken) {
        JwtTokenProvider.JwtClaims claims;
        try{
            claims = jwtTokenProvider.parse(refreshToken.getRefreshToken());
        }catch (CredentialsExpiredException e){
            throw new BizException(ResultCodeEnum.UNAUTHORIZED.getCode(),ResultCodeEnum.UNAUTHORIZED.getDesc());
        }catch (BadCredentialsException e){
            throw new BizException(ResultCodeEnum.UNAUTHORIZED.getCode(),"刷新令牌无效");
        }
        //过滤访问令牌
        if(!JwtTokenProvider.TYPE_REFRESH.equals(claims.type())){
            throw new BizException(ResultCodeEnum.UNAUTHORIZED.getCode(),"令牌类型错误");
        }
        //失效令牌
        String blacklistKey = "jwt:blacklist:" + claims.jti();
        if (redisTemplate.hasKey(blacklistKey)) {
            throw new BizException(ResultCodeEnum.UNAUTHORIZED.getCode(), "令牌已失效");
        }
        //查令牌
        Long userId = Long.valueOf(claims.userId());
        User user = userMapper.findById(userId);
        if (user == null || tokenRevocationService.isDisabled(claims.userId())
                || tokenRevocationService.isRevoked(claims.userId(), claims.issuedAt())) {
            throw new BizException(ResultCodeEnum.UNAUTHORIZED.getCode(), ResultCodeEnum.UNAUTHORIZED.getDesc());
        }
        if (!StatusEnum.ENABLED.getCode().equals(user.getStatus())) {
            throw new BizException(ResultCodeEnum.ACCOUNT_DISABLED.getCode(), ResultCodeEnum.ACCOUNT_DISABLED.getDesc());
        }
        // 轮换：旧的立即作废，TTL = 它的剩余寿命
        long ttl = claims.expiresAt().getEpochSecond() - Instant.now().getEpochSecond();
        if (ttl > 0) {
            redisTemplate.opsForValue().set(blacklistKey, "1", Duration.ofSeconds(ttl));
        }

        String uid = String.valueOf(user.getId());
        String bankId = (user.getBankId() == null || user.getBankId() == 0L)
                ? null : String.valueOf(user.getBankId());
        String expertId = (user.getExpertId() == null || user.getExpertId() == 0L) ? null : String.valueOf(user.getExpertId());
        String access  = jwtTokenProvider.createAccessToken(uid, user.getRole(),expertId, bankId);
        String refresh = jwtTokenProvider.createRefreshToken(uid);
        return new LoginVO(access, refresh, "Bearer",
                (int) jwtTokenProvider.getAccessTokenTtlSeconds(), UserUtil.toUserVO(user));

    }

    @Override
    public void logout(String authorization, String refreshToken) {
        blackList(authorization);
        blackList(refreshToken);
    }

    @Override
    public void smsCode(SmsPhoneForm form) {
        String scene = form.getScene().trim().toUpperCase();
        if (!"REGISTER".equals(scene) && !"RESET".equals(scene)) {
            throw new BizException(ResultCodeEnum.PARAM_INVALID, "scene 仅支持 REGISTER / RESET");
        }
        String phone = form.getPhone().trim();
        String key = "sms:" + scene.toLowerCase() + ":" + phone;

        // 60 秒冷却：只有一个请求能拿到这把锁
        Boolean acquired = redisTemplate.opsForValue()
                .setIfAbsent("sms:limit:" + scene.toLowerCase() + ":" + phone, "1", Duration.ofSeconds(60));
        if (!Boolean.TRUE.equals(acquired)) {
            throw new BizException("A0429", "发送过于频繁，请稍后再试");
        }

        String code = String.format("%06d", new SecureRandom().nextInt(1_000_000));
        redisTemplate.opsForValue().set(key, code, Duration.ofMinutes(5));

        // 未接入短信服务商：先打到日志
        log.info("【测试短信码】phone={} scene={} code={}", phone, scene, code);
    }

    @Override
    public void resetPassword(ResetPasswordForm form) {
        String phone = form.getPhone().trim();
        String smsKey = "sms:reset:" + phone;
        String expected = redisTemplate.opsForValue().get(smsKey);
        if (expected == null || !expected.equals(form.getSmsCode().trim())) {
            throw new BizException(ResultCodeEnum.CAPTCHA_EXPIRED_OR_INVALID.getCode(),
                    ResultCodeEnum.CAPTCHA_EXPIRED_OR_INVALID.getDesc());
        }
        if (!form.getNewPassword().matches("^(?=.*[A-Za-z])(?=.*\\d).{8,20}$")) {
            throw new BizException(ResultCodeEnum.PASSWORD_WEAK.getCode(), "密码强度不足：8-20 位且包含字母与数字");
        }

        User user = userMapper.findByPhone(phone);
        // 验证码一次性消费，无论手机号是否存在都不再可用
        redisTemplate.delete(smsKey);
        if (user == null) {
            throw new BizException(ResultCodeEnum.CAPTCHA_EXPIRED_OR_INVALID.getCode(),
                    "手机号未注册或验证码已失效");
        }
        userMapper.updatePassword(user.getId(), passwordEncoder.encode(form.getNewPassword()));
        // 重置后旧令牌立即失效，重新登录签发的新令牌仍可用
        tokenRevocationService.revokeIssuedBefore(user.getId());
    }

    /** 用户类型统一按枚举归一到大写编码，兼容前端传入的小写值。 */
    private String normalizeUserType(String raw) {
        String value = raw.trim();
        for (UserTypeEnum type : UserTypeEnum.values()) {
            if (type.getCode().equalsIgnoreCase(value) || type.name().equalsIgnoreCase(value)) {
                return type.getCode();
            }
        }
        throw new BizException(ResultCodeEnum.PARAM_INVALID, "用户类型不合法：" + raw);
    }

    private void blackList(String token){
        if (!StringUtils.hasText(token)) return;
        String raw = token.startsWith("Bearer ") ? token.substring(7) : token;
        try {
            JwtTokenProvider.JwtClaims claims = jwtTokenProvider.parse(raw);
            long ttl = claims.expiresAt().getEpochSecond() - Instant.now().getEpochSecond();
            if (ttl > 0) {
                redisTemplate.opsForValue()
                        .set("jwt:blacklist:" + claims.jti(), "1", Duration.ofSeconds(ttl));
            }
        } catch (RuntimeException ignored) {
            // 已过期或非法的令牌不做处理
        }
    }


}
