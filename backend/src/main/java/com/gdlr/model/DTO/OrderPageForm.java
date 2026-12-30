package com.gdlr.model.DTO;

import lombok.Data;

/**
 * M09-03 / M09-04 我的订单分页参数。
 */
@Data
public class OrderPageForm {
    /** 订单状态，多个用逗号分隔 */
    private String orderStatus;
    private String orderNo;
    private Integer pageNum;
    private Integer pageSize;
}
