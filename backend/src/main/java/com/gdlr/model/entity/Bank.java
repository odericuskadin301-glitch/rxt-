package com.gdlr.model.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 银行表
 * <p>
 * 对应数据库表：t_bank
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Bank {

    private Long id;                   // 主键
    private String name;               // 银行名称
    private String logoUrl;            // 机构 Logo
    private String creditCode;         // 统一社会信用代码
    private String contactName;        // 联系人
    private String contactPhone;       // 联系电话
    private String address;            // 机构地址
    private String introduction;       // 机构简介
    private Integer status;            // 状态
    private Long createBy;             // 创建人：关联 t_user.id，系统任务为 0
    private LocalDateTime createTime;  // 创建时间
    private Long updateBy;             // 更新人
    private LocalDateTime updateTime;  // 更新时间：更新时自动刷新
    private Integer deleted;           // 逻辑删除：0 正常、1 已删除
}
