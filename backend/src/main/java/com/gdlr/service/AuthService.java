package com.gdlr.service;

import com.gdlr.model.DTO.*;
import com.gdlr.model.VO.CaptchaVO;
import com.gdlr.model.VO.LoginVO;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;

public interface AuthService {
    CaptchaVO createCaptcha();

    LoginVO register(@Valid RegisterForm registerForm);

    LoginVO login(@Valid LoginForm loginForm);


    LoginVO refreshToken(@Valid RefreshTokenForm refreshToken);

    void logout(String authorization, String s);

    void smsCode(@Valid SmsPhoneForm form);

    void resetPassword(@Valid ResetPasswordForm form);
}
