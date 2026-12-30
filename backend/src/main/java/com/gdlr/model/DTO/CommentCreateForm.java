package com.gdlr.model.DTO;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

/**
 * M05-02 发表评论请求体。
 */
@Data
public class CommentCreateForm {
    /** 目标类型：GOODS/DEMAND/KNOWLEDGE/QA */
    @NotBlank(message = "targetType 不能为空")
    private String targetType;

    @NotBlank(message = "targetId 不能为空")
    private String targetId;

    /** 回复的评论 ID，一级评论不传或传 0 */
    private String parentId;

    @NotBlank(message = "评论内容不能为空")
    @Size(min = 1, max = 500, message = "评论内容长度需为 1-500 字")
    private String content;

    /** 图片文件 ID，最多 3 张 */
    @Size(max = 3, message = "评论图片最多 3 张")
    private List<String> imageFileIds;
}
