package com.gdlr.model.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 通知表
 * <p>
 * 对应数据库表：t_notification
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Notification {

    private Long id;                   // 主键
    private Long userId;               // 接收人 ID
    private String notifyType;         // 通知类型：ORDER/FINANCE/QA/APPOINTMENT/SYSTEM
    private String title;              // 标题
    private String content;            // 内容
    private Long bizId;                // 关联业务 ID：点击跳转用
    private Integer isRead;            // 是否已读
    private LocalDateTime readAt;      // 阅读时间
    private Long createBy;             // 创建人：关联 t_user.id，系统任务为 0
    private LocalDateTime createTime;  // 创建时间
    private Long updateBy;             // 更新人
    private LocalDateTime updateTime;  // 更新时间：更新时自动刷新
    private Integer deleted;           // 逻辑删除：0 正常、1 已删除
}
