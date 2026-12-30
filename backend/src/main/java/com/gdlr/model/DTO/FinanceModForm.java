package com.gdlr.model.DTO;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * M10-07 修改融资申请请求体。
 */
@Data
public class FinanceModForm {
    private BigDecimal amount;

    @Min(value = 1, message = "申请期限至少为 1 个月")
    @Max(value = 120, message = "申请期限最多为 120 个月")
    private Integer term;

    private String purpose;

    /** 补充或替换材料 */
    @Valid
    private List<FinanceMaterialItemForm> materialFileIds;

    /** 是否重新提交，默认 false */
    private Boolean submit;
}
