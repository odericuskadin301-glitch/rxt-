package com.gdlr.model.VO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

/**
 * 订单详情
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class OrderVO {
    private String id;               //订单 ID
    private String orderNo;          //订单号
    private String buyerId;          //买家 ID
    private String buyerName;        //买家昵称
    private String sellerId;         //卖家 ID
    private String sellerName;       //卖家昵称
    private BigDecimal totalAmount;  //商品总额
    private BigDecimal payAmount;    //应付金额
    private Integer payType;         //支付方式
    private Integer orderStatus;     //订单状态，见 OrderStatusEnum
    private String receiver;         //收货人
    private String receiverPhone;    //收货电话
    private String receiverAddress;  //收货地址（省市区+详细地址）
    private String remark;           //买家备注
    private List<OrderItemVO> items; //订单明细
    private String logisticsNo;      //物流单号，扩展字段
    private String paidAt;           //支付时间
    private String deliveredAt;      //发货时间
    private String receivedAt;       //收货时间
    private String createdAt;        //下单时间
}
