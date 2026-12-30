package com.gdlr.model.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 收货地址表
 * <p>
 * 对应数据库表：t_user_address
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserAddress {

    private Long id;                   // 主键
    private Long userId;               // 用户 ID：关联 t_user.id
    private String receiver;           // 收货人
    private String phone;              // 联系电话
    private String province;           // 省
    private String city;               // 市
    private String district;           // 区县
    private String detail;             // 详细地址
    private Integer isDefault;         // 是否默认：同一用户仅一条为 1
    private Long createBy;             // 创建人：关联 t_user.id，系统任务为 0
    private LocalDateTime createTime;  // 创建时间
    private Long updateBy;             // 更新人
    private LocalDateTime updateTime;  // 更新时间：更新时自动刷新
    private Integer deleted;           // 逻辑删除：0 正常、1 已删除
}
