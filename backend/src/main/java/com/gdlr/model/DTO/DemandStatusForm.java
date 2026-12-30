package com.gdlr.model.DTO;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * M03-10 变更需求状态请求体。
 */
@Data
public class DemandStatusForm {
    /** 目标状态：30 已完成、40 已关闭 */
    @NotNull(message = "需求状态不能为空")
    private Integer demandStatus;
}
