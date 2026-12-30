package com.gdlr.model.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 专家问答表
 * <p>
 * 对应数据库表：t_qa
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Qa {

    private Long id;                   // 主键
    private String title;              // 问题标题
    private String content;            // 问题描述
    private String images;             // 图片地址：JSON 数组
    private String fieldCode;          // 领域编码
    private Long askerId;              // 提问人 ID
    private Long expertId;             // 指定专家 ID：0 表示公共问题池
    private Integer qaStatus;          // 问答状态：10 待回复、20 已回复、30 已关闭
    private Integer answerCount;       // 回复数量：原子累加
    private LocalDateTime closedAt;    // 关闭时间
    private Long createBy;             // 创建人：关联 t_user.id，系统任务为 0
    private LocalDateTime createTime;  // 创建时间
    private Long updateBy;             // 更新人
    private LocalDateTime updateTime;  // 更新时间：更新时自动刷新
    private Integer deleted;           // 逻辑删除：0 正常、1 已删除
}
