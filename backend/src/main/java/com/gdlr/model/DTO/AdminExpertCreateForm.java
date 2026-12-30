package com.gdlr.model.DTO;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * M12-09 新增专家账号请求体。
 */
@Data
public class AdminExpertCreateForm {
    @NotBlank(message = "登录账号不能为空")
    @Pattern(regexp = "^[A-Za-z0-9]{4,20}$", message = "用户名需为 4-20 位字母或数字")
    private String username;

    /** 初始密码，不传则生成随机密码 */
    @Size(max = 20, message = "密码最多 20 位")
    private String password;

    @NotBlank(message = "手机号不能为空")
    @Size(max = 20, message = "手机号最多 20 字")
    private String phone;

    @NotBlank(message = "专家姓名不能为空")
    @Size(max = 30, message = "专家姓名最多 30 字")
    private String name;

    @NotBlank(message = "专业领域不能为空")
    private String fieldCode;

    @Size(max = 30, message = "职称最多 30 字")
    private String title;

    @Size(max = 100, message = "所属机构最多 100 字")
    private String organization;

    @Size(max = 500, message = "简介最多 500 字")
    private String introduction;
}
