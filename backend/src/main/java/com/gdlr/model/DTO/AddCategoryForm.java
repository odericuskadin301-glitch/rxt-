package com.gdlr.model.DTO;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class AddCategoryForm {
    @NotBlank(message = "名称不能为空")
    @Size(min = 2, max = 20, message = "名称长度需为 2-20 字")
    private String name;
    /** 父分类 ID，顶级不传或传 0 */
    private String parentId;
    /** 分类图标文件 ID */
    private String iconFileId;
    /** 排序值，默认 0 */
    private Integer sort;
}
