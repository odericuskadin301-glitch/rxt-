package com.gdlr.model.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * 可预约时段表
 * <p>
 * 对应数据库表：t_expert_schedule
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ExpertSchedule {

    private Long id;                   // 主键
    private Long expertId;             // 专家 ID
    private LocalDate scheduleDate;    // 日期
    private LocalTime startTime;       // 开始时间
    private LocalTime endTime;         // 结束时间
    private Integer capacity;          // 可预约人数
    private Integer booked;            // 已预约人数：确认预约时 +1
    private Integer status;            // 状态：0 停用、1 可预约
    private Long createBy;             // 创建人：关联 t_user.id，系统任务为 0
    private LocalDateTime createTime;  // 创建时间
    private Long updateBy;             // 更新人
    private LocalDateTime updateTime;  // 更新时间：更新时自动刷新
    private Integer deleted;           // 逻辑删除：0 正常、1 已删除
}
