package com.gdlr.model.DTO;

import lombok.Data;

/**
 * M06-11 我的提问分页参数。
 */
@Data
public class QaMyPageForm {
    private Integer qaStatus;
    private Integer pageNum;
    private Integer pageSize;
}
