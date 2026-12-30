package com.gdlr.model.DTO;

import lombok.Data;

/**
 * M06-17 / M06-18 专家工作台分页参数。
 */
@Data
public class QaExpertPageForm {
    private String fieldCode;
    private Integer pageNum;
    private Integer pageSize;
}
