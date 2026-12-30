package com.gdlr.model.DTO;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * M05-06 隐藏/恢复评论请求体。
 */
@Data
public class CommentStatusForm {
    /** 1 正常、2 已隐藏 */
    @NotNull(message = "评论状态不能为空")
    private Integer status;
    /** 处理说明 */
    private String remark;
}
