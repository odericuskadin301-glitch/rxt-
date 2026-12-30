package com.gdlr.model.DTO;

import lombok.Data;

/**
 * M06-02 专家条件查询参数。
 */
@Data
public class ExpertSearchForm {
    private String keyword;
    private String fieldCode;
    private String province;
    private Integer pageNum;
    private Integer pageSize;
}
