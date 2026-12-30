package com.gdlr.model.DTO;

import lombok.Data;

/**
 * M04-01 知识分页查询参数。
 */
@Data
public class KnowledgePageForm {
    private Integer pageNum;
    private Integer pageSize;
    private String categoryId;
    /** latest 最新、hot 热门 */
    private String sort;
}
