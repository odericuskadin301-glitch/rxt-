package com.gdlr.model.DTO;

import lombok.Data;

/**
 * M04-02 知识条件查询参数。
 */
@Data
public class KnowledgeSearchForm {
    private String keyword;
    private String categoryId;
    private String startTime;
    private String endTime;
    private Integer pageNum;
    private Integer pageSize;
}
