package com.gdlr.model.DTO;

import lombok.Data;

/**
 * M05-04 我的评论分页参数。
 */
@Data
public class CommentMyPageForm {
    private String targetType;
    private Integer pageNum;
    private Integer pageSize;
}
