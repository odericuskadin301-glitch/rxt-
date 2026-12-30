package com.gdlr.model.DTO;

import lombok.Data;

/**
 * M09-07 卖家发货请求体。
 */
@Data
public class OrderDeliverForm {
    private String logisticsNo;
    private String remark;
}
