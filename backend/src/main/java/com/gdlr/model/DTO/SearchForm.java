package com.gdlr.model.DTO;

import lombok.Data;

/**
 * M13-06 全站搜索参数。
 */
@Data
public class SearchForm {
    /** 搜索关键词，必填 */
    private String keyword;
    /** 限定类型：GOODS/DEMAND/KNOWLEDGE/EXPERT，不传为全部 */
    private String type;
    private Integer pageNum;
    private Integer pageSize;
}
