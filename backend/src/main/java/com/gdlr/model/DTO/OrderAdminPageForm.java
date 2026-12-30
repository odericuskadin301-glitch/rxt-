package com.gdlr.model.DTO;

import lombok.Data;

/**
 * M09-11 平台订单列表查询参数。
 */
@Data
public class OrderAdminPageForm {
    private String orderNo;
    private Integer orderStatus;
    private String startTime;
    private String endTime;
    private Integer pageNum;
    private Integer pageSize;
}
