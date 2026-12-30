package com.gdlr.model.DTO;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * M10-10 上传融资材料请求体。
 */
@Data
public class FinanceMaterialUploadForm {
    @NotBlank(message = "材料类型不能为空")
    private String materialType;

    @NotBlank(message = "文件 ID 不能为空")
    private String fileId;
}
