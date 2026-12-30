package com.gdlr.model.DTO;

import lombok.Data;

/**
 * M05-05 评论管理列表查询参数。
 */
@Data
public class CommentManagePageForm {
    private String targetType;
    /** 1 正常、2 已隐藏 */
    private Integer status;
    private String keyword;
    private Integer pageNum;
    private Integer pageSize;
}
