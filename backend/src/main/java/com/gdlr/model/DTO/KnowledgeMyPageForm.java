package com.gdlr.model.DTO;

import lombok.Data;

/**
 * M04-05 我的知识分页参数。
 */
@Data
public class KnowledgeMyPageForm {
    private Integer knowledgeStatus;
    private Integer pageNum;
    private Integer pageSize;
}
