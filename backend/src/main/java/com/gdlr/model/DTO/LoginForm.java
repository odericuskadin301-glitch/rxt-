package com.gdlr.model.DTO;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class LoginForm {
    @NotBlank(message = "用户名不能为空")
    private String username;
    @NotBlank(message = "密码不能为空")
    private String password;
    @NotBlank(message = "图形标识不能为空")
    private String captchaKey;
    @NotBlank(message = "图形验证码不能为空")
    private String captchaCode;
    private String clientType = "WEB";
}
