package com.gdlr.model.DTO;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UserInfoForm {
    @Size(max = 30, message = "昵称最多 30 字")
    private String nickname;
    @Size(max = 30, message = "真实姓名最多 30 字")
    private String realName;
    @Min(value = 0, message = "性别只能为 0、1、2")
    @Max(value = 2, message = "性别只能为 0、1、2")
    private Integer gender;
    @Size(max = 100, message = "邮箱最多 100 字")
    private String email;
    private String avatarFileId;
    @Size(max = 20, message = "手机号最多 20 字")
    private String phone;
    @Size(max = 20, message = "用户类型最多 20 字")
    private String userType;
}
