package com.gdlr.model.DTO;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * M04-06 新增农业知识请求体。
 */
@Data
public class KnowledgePublishForm {
    @NotBlank(message = "标题不能为空")
    @Size(min = 5, max = 60, message = "标题长度需为 5-60 字")
    private String title;

    @NotBlank(message = "知识分类 ID 不能为空")
    private String categoryId;

    @NotBlank(message = "摘要不能为空")
    @Size(min = 20, max = 200, message = "摘要长度需为 20-200 字")
    private String summary;

    @NotBlank(message = "正文不能为空")
    private String content;

    /** 封面图文件 ID */
    private String coverFileId;

    /** 是否提交审核，默认 true */
    private Boolean submit;
}
