package com.gdlr.model.DTO;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * M10-04 提交融资申请请求体。
 */
@Data
public class FinanceCreateForm {
    @NotBlank(message = "受理银行 ID 不能为空")
    private String bankId;

    /** 融资产品 ID，不传表示自选方案 */
    private String productId;

    @NotNull(message = "申请金额不能为空")
    @DecimalMin(value = "0.01", message = "申请金额必须大于 0")
    private BigDecimal amount;

    @NotNull(message = "申请期限不能为空")
    @Min(value = 1, message = "申请期限至少为 1 个月")
    @Max(value = 120, message = "申请期限最多为 120 个月")
    private Integer term;

    @NotBlank(message = "资金用途不能为空")
    @Size(min = 10, max = 500, message = "资金用途长度需为 10-500 字")
    private String purpose;

    /** 材料清单，至少包含 ID_CARD */
    @Valid
    private List<FinanceMaterialItemForm> materialFileIds;

    /** 是否直接提交，默认 true */
    private Boolean submit;
}
