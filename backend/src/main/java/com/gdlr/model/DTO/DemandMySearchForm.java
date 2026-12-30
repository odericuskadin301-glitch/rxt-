package com.gdlr.model.DTO;

import lombok.Data;

/**
 * M03-06 我的需求条件查询参数。
 */
@Data
public class DemandMySearchForm {
    private String keyword;
    private Integer demandStatus;
    /** 发布时间起，yyyy-MM-dd HH:mm:ss */
    private String startTime;
    /** 发布时间止，yyyy-MM-dd HH:mm:ss */
    private String endTime;
    private Integer pageNum;
    private Integer pageSize;
}
