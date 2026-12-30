package com.gdlr.model.DTO;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.math.BigDecimal;

/**
 * M11-04 融资审核请求体。
 */
@Data
public class FinanceReviewForm {
    /** 审核动作：APPROVE 通过、REJECT 拒绝、SUPPLEMENT 补充材料、LOAN 放款 */
    @NotBlank(message = "审核动作不能为空")
    private String result;

    /** 审核意见，REJECT / SUPPLEMENT 时必填 */
    private String auditRemark;

    /** 批准金额，APPROVE 时可小于申请金额 */
    @DecimalMin(value = "0.01", message = "批准金额必须大于 0")
    private BigDecimal approvedAmount;

    /** 批准期限（月） */
    @Min(value = 1, message = "批准期限至少为 1 个月")
    @Max(value = 120, message = "批准期限最多为 120 个月")
    private Integer approvedTerm;
}
