package com.gdlr.model.DTO;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * M12-04 后台修改用户请求体。
 */
@Data
public class AdminUserUpdateForm {
    @Size(max = 30, message = "昵称最多 30 字")
    private String nickname;

    @Size(max = 30, message = "真实姓名最多 30 字")
    private String realName;

    @Size(max = 20, message = "手机号最多 20 字")
    private String phone;

    @Email(message = "邮箱格式不正确")
    @Size(max = 100, message = "邮箱最多 100 字")
    private String email;

    /** 角色码：USER / EXPERT / BANK / ADMIN */
    private String role;

    /** 用户类型：FARMER / BUYER / CONSUMER */
    private String userType;
}
