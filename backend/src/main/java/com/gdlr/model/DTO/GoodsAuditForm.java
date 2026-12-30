package com.gdlr.model.DTO;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * M02-19 商品审核请求体。
 */
@Data
public class GoodsAuditForm {
    /** 1 通过、2 驳回 */
    @NotNull(message = "审核状态不能为空")
    private Integer auditStatus;
    /** 审核意见，驳回时必填 */
    private String auditRemark;
}
