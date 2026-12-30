package com.gdlr.model.VO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 订单各状态数量，用于个人中心角标
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class OrderCountVO {
    private Integer toPay;     //待支付
    private Integer toDeliver; //待发货
    private Integer toReceive; //待收货
    private Integer completed; //已完成
    private Integer canceled;  //已取消/已关闭
}
