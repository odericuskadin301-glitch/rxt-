package com.gdlr.model.DTO;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * M04-11 知识审核请求体。
 */
@Data
public class KnowledgeAuditForm {
    /** 1 通过、2 驳回 */
    @NotNull(message = "审核状态不能为空")
    private Integer auditStatus;
    /** 审核意见，驳回时必填 */
    private String auditRemark;
}
