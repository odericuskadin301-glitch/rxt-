package com.gdlr.model.DTO;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class RefreshTokenForm {
    @NotBlank(message = "刷新令牌不能为空")
    private String refreshToken;
}
