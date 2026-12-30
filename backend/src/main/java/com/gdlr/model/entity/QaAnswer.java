package com.gdlr.model.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 问答回复表
 * <p>
 * 对应数据库表：t_qa_answer
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class QaAnswer {

    private Long id;                   // 主键
    private Long qaId;                 // 问答 ID
    private Long expertId;             // 专家 ID
    private String content;            // 回复内容
    private Long createBy;             // 创建人：关联 t_user.id，系统任务为 0
    private LocalDateTime createTime;  // 创建时间
    private Long updateBy;             // 更新人
    private LocalDateTime updateTime;  // 更新时间：更新时自动刷新
    private Integer deleted;           // 逻辑删除：0 正常、1 已删除
}
