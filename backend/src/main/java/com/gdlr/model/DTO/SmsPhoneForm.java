package com.gdlr.model.DTO;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.NonNull;

@Data
public class SmsPhoneForm {
    @NotBlank(message = "手机号不能为空")
    private String phone;
    @NotBlank(message = "使用场景不能为空")
    private String scene;
}
