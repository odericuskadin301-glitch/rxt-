package com.gdlr.model.DTO;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

/**
 * M08-06 批量删除购物车项请求体。
 */
@Data
public class CartBatchDeleteForm {
    @NotEmpty(message = "ID 列表不能为空")
    @Size(max = 100, message = "一次最多删除 100 项")
    private List<String> ids;
}
