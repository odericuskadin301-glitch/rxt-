package com.gdlr.model.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 评论表
 * <p>
 * 对应数据库表：t_comment
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Comment {

    private Long id;                   // 主键
    private String targetType;         // 目标类型：GOODS/DEMAND/KNOWLEDGE/QA
    private Long targetId;             // 目标 ID
    private Long parentId;             // 父评论 ID：一级评论为 0
    private String content;            // 评论内容
    private String images;             // 图片地址：JSON 数组，最多 3 张
    private Long userId;               // 评论人 ID
    private Integer status;            // 状态：1 正常、2 已隐藏
    private String remark;             // 处理说明
    private Long createBy;             // 创建人：关联 t_user.id，系统任务为 0
    private LocalDateTime createTime;  // 创建时间
    private Long updateBy;             // 更新人
    private LocalDateTime updateTime;  // 更新时间：更新时自动刷新
    private Integer deleted;           // 逻辑删除：0 正常、1 已删除
}
