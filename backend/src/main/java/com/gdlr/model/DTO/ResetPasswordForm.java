package com.gdlr.model.DTO;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ResetPasswordForm {
    @NotBlank(message = "手机号不能为空")
    private String phone;
    @NotBlank(message = "验证码不能为空")
    private String smsCode;
    @NotBlank(message = "新密码不能为空")
    private String newPassword;
}
