package com.gdlr.model.DTO;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

/**
 * M06-10 提交问题请求体。
 */
@Data
public class QaCreateForm {
    @NotBlank(message = "问题标题不能为空")
    @Size(min = 5, max = 50, message = "问题标题长度需为 5-50 字")
    private String title;

    @NotBlank(message = "问题描述不能为空")
    @Size(min = 10, max = 1000, message = "问题描述长度需为 10-1000 字")
    private String content;

    /** 图片文件 ID，最多 3 张 */
    @Size(max = 3, message = "问题图片最多 3 张")
    private List<String> imageFileIds;

    @NotBlank(message = "问题领域编码不能为空")
    private String fieldCode;

    /** 指定专家 ID，不传则进入公共问题池 */
    private String expertId;
}
