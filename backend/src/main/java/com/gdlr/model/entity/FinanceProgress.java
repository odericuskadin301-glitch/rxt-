package com.gdlr.model.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 融资进度表
 * <p>
 * 对应数据库表：t_finance_progress
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class FinanceProgress {

    private Long id;                   // 主键
    private Long financeId;            // 融资 ID
    private Integer fromStatus;        // 变更前状态
    private Integer toStatus;          // 变更后状态
    private String opinion;            // 处理意见
    private Long operatorId;           // 操作人 ID
    private String operatorName;       // 操作人
    private String operatorRole;       // 操作人角色
    private LocalDateTime createTime;  // 操作时间
}
