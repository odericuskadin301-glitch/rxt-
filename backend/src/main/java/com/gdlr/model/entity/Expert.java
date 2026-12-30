package com.gdlr.model.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 专家表
 * <p>
 * 对应数据库表：t_expert
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Expert {

    private Long id;                   // 主键
    private Long userId;               // 用户 ID：关联 t_user.id
    private String name;               // 专家姓名
    private String avatarUrl;          // 头像
    private String fieldCode;          // 专业领域编码
    private String title;              // 职称
    private String organization;       // 所属机构
    private String province;           // 服务省份
    private String city;               // 服务城市
    private String introduction;       // 个人简介
    private String serviceModes;       // 服务方式：逗号分隔
    private BigDecimal rating;         // 评分：0.0-5.0
    private Integer answeredCount;     // 累计回复数
    private Integer appointmentCount;  // 累计预约数
    private Integer status;            // 状态
    private Long createBy;             // 创建人：关联 t_user.id，系统任务为 0
    private LocalDateTime createTime;  // 创建时间
    private Long updateBy;             // 更新人
    private LocalDateTime updateTime;  // 更新时间：更新时自动刷新
    private Integer deleted;           // 逻辑删除：0 正常、1 已删除
}
