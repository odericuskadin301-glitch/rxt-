package com.gdlr.model.DTO;

import lombok.Data;

/**
 * M10-05 / M10-09 融资申请分页参数。
 */
@Data
public class FinancePageForm {
    private Integer financeStatus;
    private Integer pageNum;
    private Integer pageSize;
}
