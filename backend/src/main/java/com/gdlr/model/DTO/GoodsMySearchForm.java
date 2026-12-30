package com.gdlr.model.DTO;

import lombok.Data;

/**
 * M02-12 我的货源条件查询参数。
 */
@Data
public class GoodsMySearchForm {
    private String keyword;
    private Integer goodsStatus;
    private Integer auditStatus;
    /** 发布时间起，yyyy-MM-dd HH:mm:ss */
    private String startTime;
    /** 发布时间止，yyyy-MM-dd HH:mm:ss */
    private String endTime;
    private Integer pageNum;
    private Integer pageSize;
}
