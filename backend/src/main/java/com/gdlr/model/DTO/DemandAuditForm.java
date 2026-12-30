package com.gdlr.model.DTO;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * M03-12 需求审核请求体。
 */
@Data
public class DemandAuditForm {
    /** 1 通过、2 驳回 */
    @NotNull(message = "审核状态不能为空")
    private Integer auditStatus;
    /** 审核意见，驳回时必填 */
    private String auditRemark;
}
