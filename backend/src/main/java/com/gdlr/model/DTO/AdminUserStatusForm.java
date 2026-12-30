package com.gdlr.model.DTO;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * M12-05 启用/禁用用户请求体。
 */
@Data
public class AdminUserStatusForm {
    /** 1 正常、0 禁用 */
    @NotNull(message = "账号状态不能为空")
    @Min(value = 0, message = "账号状态只能为 0 或 1")
    @Max(value = 1, message = "账号状态只能为 0 或 1")
    private Integer status;

    @Size(max = 200, message = "操作说明最多 200 字")
    private String remark;
}
