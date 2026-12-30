package com.gdlr.controller;

import com.gdlr.common.api.Result;
import com.gdlr.model.DTO.*;
import com.gdlr.model.VO.CaptchaVO;
import com.gdlr.model.VO.LoginVO;
import com.gdlr.service.AuthService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import lombok.Value;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    //匿名,M01-01 获取图形验证码
    @GetMapping("/captcha")
    public Result<CaptchaVO> captcha(@RequestParam(defaultValue = "120") Integer width,
                                     @RequestParam(defaultValue = "40") Integer height){
        return Result.ok(authService.createCaptcha());
    }

    //匿名，M01-02 用户注册
    @PostMapping("/register")
    public Result<LoginVO> register(@Valid @RequestBody RegisterForm registerForm){
        return Result.ok(authService.register(registerForm));
    }

    //匿名，M01-03 用户登录
    @PostMapping("/login")
    public Result<LoginVO> login(@Valid @RequestBody LoginForm loginForm){
        return Result.ok(authService.login(loginForm));
    }

    //refreshToken,M01-04 刷新访问令牌
    @PostMapping("/refresh")
    public Result<LoginVO> refreshToken(@Valid @RequestBody RefreshTokenForm refreshToken){
        return Result.ok(authService.refreshToken(refreshToken));
    }

    //登录用户，M01-05 退出登录
    @PostMapping("/logout")
    public Result<Boolean> logout(@RequestHeader(value = "Authorization",required = false) String authorization,
                                  @RequestBody(required = false) RefreshTokenForm refreshToken){
        authService.logout(authorization, refreshToken == null ? null : refreshToken.getRefreshToken());
        return Result.ok(true);
    }

    //匿名,M01-06 发送短信验证码
    @PostMapping("/sms-code")
    public Result<Boolean> smsCode(@Valid @RequestBody SmsPhoneForm form){
        authService.smsCode(form);
        return Result.ok(true);
    }

    //匿名 M01-07 重置密码（忘记密码）
    @PostMapping("/password/reset")
    public Result<Object> reset(@Valid @RequestBody ResetPasswordForm form){
        authService.resetPassword(form);
        return Result.ok(null);
    }




}
