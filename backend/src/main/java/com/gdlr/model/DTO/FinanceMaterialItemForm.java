package com.gdlr.model.DTO;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 融资材料项。
 */
@Data
public class FinanceMaterialItemForm {
    @NotBlank(message = "材料类型不能为空")
    private String materialType;

    @NotBlank(message = "文件 ID 不能为空")
    private String fileId;
}
