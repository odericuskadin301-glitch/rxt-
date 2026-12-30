package com.gdlr.model.VO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 评论
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class CommentVO {
    private String id;                //评论 ID
    private String targetType;        //目标类型，见 TargetTypeEnum
    private String targetId;          //目标 ID
    private String parentId;          //父评论 ID，一级评论为 0
    private String content;           //评论内容
    private List<String> images;      //评论图片
    private String userId;            //评论人 ID
    private String userName;          //评论人昵称
    private String userAvatar;        //评论人头像
    private Integer status;           //状态：1 正常、2 已隐藏
    private List<CommentVO> children; //子评论，仅一级评论返回
    private String createdAt;         //评论时间
}
