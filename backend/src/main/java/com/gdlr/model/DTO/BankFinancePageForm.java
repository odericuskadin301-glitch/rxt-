package com.gdlr.model.DTO;

import lombok.Data;

import java.math.BigDecimal;

/**
 * M11-02 银行端融资申请分页参数。
 * <p>bankId 由令牌解析，不接受前端传入。
 */
@Data
public class BankFinancePageForm {
    private Integer financeStatus;
    private String keyword;
    private BigDecimal minAmount;
    private BigDecimal maxAmount;
    private Integer pageNum;
    private Integer pageSize;
}
