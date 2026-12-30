package com.gdlr.model.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 用户表
 * <p>
 * 对应数据库表：t_user
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class User {

    private Long id;                    // 主键：雪花 ID
    private String username;            // 登录账号：4-20 位字母数字
    private String password;            // 密码：BCrypt 哈希值
    private String nickname;            // 昵称
    private String realName;            // 真实姓名
    private String avatarUrl;           // 头像地址
    private String phone;               // 手机号：登录与找回密码凭证
    private String email;               // 邮箱
    private String role;                // 角色：USER/EXPERT/BANK/ADMIN
    private String userType;            // 用户类型：FARMER/BUYER/CONSUMER
    private Integer gender;             // 性别：0 未知、1 男、2 女
    private Integer status;             // 账号状态：0 禁用、1 正常
    private Long expertId;              // 关联专家 ID：专家角色使用
    private Long bankId;                // 关联银行 ID：银行角色使用
    private LocalDateTime lastLoginAt;  // 最后登录时间
    private String lastLoginIp;         // 最后登录 IP
    private Integer loginFailCount;     // 连续失败次数：达到 5 次锁定
    private LocalDateTime lockedUntil;  // 锁定截止时间：锁定期间禁止登录
    private String remark;              // 备注
    private Long createBy;              // 创建人：关联 t_user.id，系统任务为 0
    private LocalDateTime createTime;   // 创建时间
    private Long updateBy;              // 更新人
    private LocalDateTime updateTime;   // 更新时间：更新时自动刷新
    private Integer deleted;            // 逻辑删除：0 正常、1 已删除
}
