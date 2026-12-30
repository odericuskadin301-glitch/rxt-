package com.gdlr.model.DTO;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * M12-18 修改银行账号请求体。
 */
@Data
public class AdminBankUpdateForm {
    @Size(max = 100, message = "银行名称最多 100 字")
    private String name;

    @Size(max = 30, message = "联系人最多 30 字")
    private String contactName;

    @Size(max = 20, message = "联系电话最多 20 字")
    private String contactPhone;

    /** 1 正常、0 停用 */
    @Min(value = 0, message = "状态只能为 0 或 1")
    @Max(value = 1, message = "状态只能为 0 或 1")
    private Integer status;
}
