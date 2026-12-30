package com.gdlr.model.DTO;

import lombok.Data;

/**
 * M12-16 后台银行分页参数。
 */
@Data
public class AdminBankPageForm {
    private String keyword;
    private Integer status;
    private Integer pageNum;
    private Integer pageSize;
}
