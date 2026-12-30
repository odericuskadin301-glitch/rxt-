package com.gdlr.model.DTO;

import lombok.Data;

/**
 * M09-02 订单支付确认请求体。
 */
@Data
public class OrderPayForm {
    /** 支付方式，默认 1 线下付款 */
    private Integer payType;
    /** 收款说明 */
    private String payRemark;
}
