package com.gdlr.model.DTO;

import lombok.Data;

/**
 * M06-08 问答条件查询参数。
 */
@Data
public class QaSearchForm {
    private String keyword;
    private String fieldCode;
    private Integer qaStatus;
    private Integer pageNum;
    private Integer pageSize;
}
