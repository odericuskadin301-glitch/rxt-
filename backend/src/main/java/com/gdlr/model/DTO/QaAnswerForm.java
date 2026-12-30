package com.gdlr.model.DTO;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * M06-16 专家回复问答请求体。
 */
@Data
public class QaAnswerForm {
    @NotBlank(message = "回复内容不能为空")
    @Size(min = 10, max = 2000, message = "回复内容长度需为 10-2000 字")
    private String content;
}
