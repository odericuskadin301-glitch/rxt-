package com.gdlr.model.QUERY;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * 农业知识查询条件
 */
@Data
@EqualsAndHashCode(callSuper = true)
@AllArgsConstructor
@NoArgsConstructor
public class KnowledgeQuery extends PageQuery {
    private String keyword;          //关键字，匹配标题、摘要、正文
    private String categoryId;       //知识分类 ID
    private String authorId;         //作者 ID
    private Integer knowledgeStatus; //知识状态，见 KnowledgeStatusEnum
    private Integer auditStatus;     //审核状态，见 AuditStatusEnum，管理端使用
    private String startTime;        //发布时间区间起点
    private String endTime;          //发布时间区间终点
    private String sort;             //排序方式：latest、hot

    /** true 时仅查询已发布且审核通过的知识，供匿名浏览接口使用 */
    private Boolean publicOnly;
}
