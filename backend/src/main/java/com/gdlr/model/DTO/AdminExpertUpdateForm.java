package com.gdlr.model.DTO;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * M12-10 修改专家账号请求体。
 */
@Data
public class AdminExpertUpdateForm {
    /** 1 正常、0 停用 */
    @Min(value = 0, message = "状态只能为 0 或 1")
    @Max(value = 1, message = "状态只能为 0 或 1")
    private Integer status;

    @Size(max = 30, message = "专家姓名最多 30 字")
    private String name;

    private String fieldCode;

    @Size(max = 30, message = "职称最多 30 字")
    private String title;

    @Size(max = 100, message = "所属机构最多 100 字")
    private String organization;
}
