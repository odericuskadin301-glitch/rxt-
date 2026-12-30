package com.gdlr.model.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 预约表
 * <p>
 * 对应数据库表：t_appointment
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Appointment {

    private Long id;                        // 主键
    private Long expertId;                  // 专家 ID
    private Long userId;                    // 预约人 ID
    private Long scheduleId;                // 时段 ID
    private String phone;                   // 联系电话
    private LocalDateTime appointmentTime;  // 预约时间：日期 + 开始时间
    private Integer duration;               // 预计时长：分钟
    private String topic;                   // 指导主题
    private String description;             // 问题描述
    private Integer appointmentStatus;      // 预约状态：10 待确认、20 已确认、30 已拒绝、40 已完成、90 已取消
    private String handleRemark;            // 处理意见
    private String summary;                 // 指导结论
    private Long createBy;                  // 创建人：关联 t_user.id，系统任务为 0
    private LocalDateTime createTime;       // 创建时间
    private Long updateBy;                  // 更新人
    private LocalDateTime updateTime;       // 更新时间：更新时自动刷新
    private Integer deleted;                // 逻辑删除：0 正常、1 已删除
}
