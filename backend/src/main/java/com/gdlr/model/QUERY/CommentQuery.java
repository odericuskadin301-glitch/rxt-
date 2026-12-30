package com.gdlr.model.QUERY;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * 评论查询条件
 */
@Data
@EqualsAndHashCode(callSuper = true)
@AllArgsConstructor
@NoArgsConstructor
public class CommentQuery extends PageQuery {
    private String targetType; //目标类型，见 TargetTypeEnum
    private String targetId;   //目标 ID
    private Integer status;    //评论状态：1 正常、2 已隐藏
    private String userId;     //评论人 ID，管理端使用
    private String keyword;    //评论内容关键词
    private String startTime;  //评论时间区间起点
    private String endTime;    //评论时间区间终点

    /** 仅查询一级评论（parent_id = 0），用于 M05-01 */
    private Boolean topLevelOnly;
    /** 当前访问者用户 ID，用于“被隐藏评论仅本人与管理员可见” */
    private Long viewerUserId;
    /** 管理员视角：可见全部状态 */
    private Boolean adminView;
}
