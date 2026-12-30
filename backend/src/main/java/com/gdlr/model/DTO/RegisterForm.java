package com.gdlr.model.DTO;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class RegisterForm {
    @NotBlank(message = "用户名不能为空")
    private String username;
    @NotBlank(message = "密码不能为空")
    private String password;
    @NotBlank(message = "确认密码不能为空")
    private String confirmPassword;
    @NotBlank(message = "电话不能为空")
    private String phone;
    @NotBlank(message = "短信验证码不能为空")
    private String smsCode;
    private String nickname;
    @NotBlank(message = "用户类型不能为空")
    private String userType;
    @NotNull(message = "请勾选用户协议")
    @AssertTrue(message = "请勾选用户协议")
    private Boolean agreement;
}
