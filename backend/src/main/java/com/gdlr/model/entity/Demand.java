package com.gdlr.model.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 求购需求表
 * <p>
 * 对应数据库表：t_demand
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Demand {

    private Long id;                   // 主键
    private String title;              // 需求标题
    private Long categoryId;           // 品类 ID
    private BigDecimal quantity;       // 求购数量
    private String unit;               // 数量单位
    private BigDecimal expectPrice;    // 期望单价：为空表示面议
    private LocalDate deliveryDate;    // 期望交付日期
    private String province;           // 交付省份
    private String city;               // 交付城市
    private String description;        // 详细要求
    private String contactName;        // 联系人
    private String contactPhone;       // 联系电话
    private Integer demandStatus;      // 需求状态：10 待审核、20 进行中、30 完成、40 关闭、50 驳回
    private Integer auditStatus;       // 审核状态
    private String auditRemark;        // 审核意见
    private Long auditBy;              // 审核人
    private LocalDateTime auditTime;   // 审核时间
    private Long publisherId;          // 发布者 ID
    private Long createBy;             // 创建人：关联 t_user.id，系统任务为 0
    private LocalDateTime createTime;  // 创建时间
    private Long updateBy;             // 更新人
    private LocalDateTime updateTime;  // 更新时间：更新时自动刷新
    private Integer deleted;           // 逻辑删除：0 正常、1 已删除
}
