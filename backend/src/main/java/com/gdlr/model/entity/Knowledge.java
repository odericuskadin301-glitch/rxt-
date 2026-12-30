package com.gdlr.model.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 农业知识表
 * <p>
 * 对应数据库表：t_knowledge
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Knowledge {

    private Long id;                    // 主键
    private String title;               // 标题
    private String summary;             // 摘要
    private String content;             // 正文：富文本 HTML
    private String coverUrl;            // 封面图
    private Long categoryId;            // 分类 ID
    private Long authorId;              // 作者专家 ID
    private Integer viewCount;          // 阅读量
    private Integer knowledgeStatus;    // 知识状态：10 草稿、20 待审核、30 发布、40 下架、50 驳回
    private Integer auditStatus;        // 审核状态
    private String auditRemark;         // 审核意见
    private Long auditBy;               // 审核人
    private LocalDateTime auditTime;    // 审核时间
    private LocalDateTime publishedAt;  // 发布时间
    private Long createBy;              // 创建人：关联 t_user.id，系统任务为 0
    private LocalDateTime createTime;   // 创建时间
    private Long updateBy;              // 更新人
    private LocalDateTime updateTime;   // 更新时间：更新时自动刷新
    private Integer deleted;            // 逻辑删除：0 正常、1 已删除
}
