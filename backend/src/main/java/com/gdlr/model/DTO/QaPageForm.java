package com.gdlr.model.DTO;

import lombok.Data;

/**
 * M06-07 问答分页查询参数。
 */
@Data
public class QaPageForm {
    private Integer pageNum;
    private Integer pageSize;
    private String fieldCode;
    private Integer qaStatus;
}
