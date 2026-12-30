package com.gdlr.model.VO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 农业知识详情
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class KnowledgeVO {
    private String id;               //知识 ID
    private String title;            //标题
    private String summary;          //摘要，列表页展示
    private String content;          //正文（富文本 HTML），列表接口不返回
    private String coverUrl;         //封面图
    private String categoryId;       //知识分类 ID
    private String categoryName;     //分类名称
    private String authorId;         //作者用户 ID
    private String authorName;       //作者姓名
    private String authorAvatar;     //作者头像
    private Integer viewCount;       //阅读量
    private Integer knowledgeStatus; //知识状态，见 KnowledgeStatusEnum
    private Integer auditStatus;     //审核状态，见 AuditStatusEnum
    private String auditRemark;      //审核意见
    private String publishedAt;      //发布时间
    private String createdAt;        //创建时间
}
