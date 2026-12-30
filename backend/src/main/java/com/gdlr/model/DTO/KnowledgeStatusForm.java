package com.gdlr.model.DTO;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * M04-09 发布/下架知识请求体。
 */
@Data
public class KnowledgeStatusForm {
    /** 目标状态：30 发布、40 下架 */
    @NotNull(message = "知识状态不能为空")
    private Integer knowledgeStatus;
}
