package com.gdlr.model.DTO;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

/**
 * M12-15 字典整体覆盖保存请求体。
 */
@Data
public class DictSaveForm {
    @NotNull(message = "字典项列表不能为空")
    @Valid
    private List<DictItemForm> items;

    /**
     * 字典项。
     */
    @Data
    public static class DictItemForm {
        @NotBlank(message = "字典编码不能为空")
        private String code;

        @NotBlank(message = "字典名称不能为空")
        private String name;

        private Integer sort;
    }
}
