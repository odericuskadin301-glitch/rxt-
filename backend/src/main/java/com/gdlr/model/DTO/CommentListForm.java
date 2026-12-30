package com.gdlr.model.DTO;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * M05-01 评论列表查询参数。
 */
@Data
public class CommentListForm {
    /** 目标类型：GOODS/DEMAND/KNOWLEDGE/QA */
    @NotBlank(message = "targetType 不能为空")
    private String targetType;
    @NotBlank(message = "targetId 不能为空")
    private String targetId;
    private Integer pageNum;
    private Integer pageSize;
}
