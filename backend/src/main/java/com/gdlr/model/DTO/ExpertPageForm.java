package com.gdlr.model.DTO;

import lombok.Data;

/**
 * M06-01 专家分页查询参数。
 */
@Data
public class ExpertPageForm {
    private Integer pageNum;
    private Integer pageSize;
    private String fieldCode;
    /** default / answeredDesc / ratingDesc */
    private String sort;
}
