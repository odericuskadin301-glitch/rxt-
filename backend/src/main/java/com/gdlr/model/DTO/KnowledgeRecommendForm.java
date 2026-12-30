package com.gdlr.model.DTO;

import lombok.Data;

/**
 * M04-04 推荐知识参数。
 */
@Data
public class KnowledgeRecommendForm {
    /** 返回条数，默认 4，最大 10 */
    private Integer limit;
}
