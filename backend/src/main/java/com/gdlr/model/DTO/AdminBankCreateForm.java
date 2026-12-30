package com.gdlr.model.DTO;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * M12-17 新增银行账号请求体：同时创建银行机构与 role=BANK 的登录账号。
 */
@Data
public class AdminBankCreateForm {
    @NotBlank(message = "银行名称不能为空")
    @Size(max = 100, message = "银行名称最多 100 字")
    private String name;

    @Size(max = 50, message = "统一社会信用代码最多 50 字")
    private String creditCode;

    @Size(max = 30, message = "联系人最多 30 字")
    private String contactName;

    @Size(max = 20, message = "联系电话最多 20 字")
    private String contactPhone;

    @NotBlank(message = "银行用户登录账号不能为空")
    @Pattern(regexp = "^[A-Za-z0-9]{4,20}$", message = "用户名需为 4-20 位字母或数字")
    private String username;

    /** 初始密码，不传则生成随机密码 */
    @Size(max = 20, message = "密码最多 20 位")
    private String password;

    @NotBlank(message = "银行用户手机号不能为空")
    @Size(max = 20, message = "手机号最多 20 字")
    private String phone;
}
