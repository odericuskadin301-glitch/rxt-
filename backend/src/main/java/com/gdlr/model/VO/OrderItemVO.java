package com.gdlr.model.VO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * 订单明细项
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class OrderItemVO {
    private String id;         //明细 ID
    private String orderId;    //订单 ID
    private String goodsId;    //商品 ID
    private String title;      //商品标题（下单时快照）
    private String coverUrl;   //商品封面快照
    private BigDecimal price;  //成交单价
    private Integer quantity;  //数量
    private BigDecimal amount; //小计金额
}
