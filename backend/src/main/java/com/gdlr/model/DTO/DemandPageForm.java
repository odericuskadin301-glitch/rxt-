package com.gdlr.model.DTO;

import lombok.Data;

/**
 * M03-01 需求分页查询参数。
 */
@Data
public class DemandPageForm {
    private Integer pageNum;
    private Integer pageSize;
    private String categoryId;
    /** latest / quantityDesc / deadlineAsc */
    private String sort;
}
