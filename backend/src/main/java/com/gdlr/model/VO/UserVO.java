package com.gdlr.model.VO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 用户信息，不包含密码等敏感字段
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserVO {
    private String id;          //用户 ID
    private String username;    //登录账号
    private String nickname;    //昵称
    private String realName;    //真实姓名
    private String avatarUrl;   //头像地址
    private String phone;       //手机号（脱敏返回，如 138****8000）
    private String email;       //邮箱
    private String role;        //角色码，见 RoleEnum
    private String roleName;    //角色名称
    private String userType;    //用户类型：FARMER / BUYER / CONSUMER，见 UserTypeEnum
    private Integer gender;     //性别：0 未知、1 男、2 女
    private Integer status;     //账号状态：1 正常、0 禁用
    private String expertId;    //专家 ID，仅专家角色返回
    private String bankId;      //银行 ID，仅银行角色返回
    private String createdAt;   //注册时间
    private String lastLoginAt; //最近登录时间
}
