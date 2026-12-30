package com.gdlr.model.DTO;

import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * M12-06 重置用户密码请求体。
 */
@Data
public class AdminUserPasswordForm {
    /** 新密码，不传则生成随机初始密码 */
    @Size(max = 20, message = "密码最多 20 位")
    private String newPassword;
}
