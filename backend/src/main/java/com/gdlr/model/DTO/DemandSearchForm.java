package com.gdlr.model.DTO;

import lombok.Data;

/**
 * M03-02 需求条件查询参数。
 */
@Data
public class DemandSearchForm {
    private String keyword;
    private String categoryId;
    private String province;
    private String city;
    private Integer pageNum;
    private Integer pageSize;
}
