package com.gdlr.model.QUERY;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * 求购需求查询条件
 */
@Data
@EqualsAndHashCode(callSuper = true)
@AllArgsConstructor
@NoArgsConstructor
public class DemandQuery extends PageQuery {
    private String keyword;       //关键字，匹配标题、品类、说明
    private String categoryId;    //品类 ID
    private Integer demandStatus; //需求状态，见 DemandStatusEnum
    private Integer auditStatus;  //审核状态，见 AuditStatusEnum，管理端使用
    private String province;      //交付地区-省
    private String city;          //交付地区-市
    private String publisherId;   //发布者 ID，管理端使用
    private String startTime;     //发布时间区间起点
    private String endTime;       //发布时间区间终点
    private String sort;          //排序方式：latest、quantityDesc、deadlineAsc

    /** true 时仅查询进行中且审核通过的需求，供匿名浏览接口使用 */
    private Boolean publicOnly;
}
