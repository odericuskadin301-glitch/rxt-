package com.gdlr.model.QUERY;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * 订单查询条件
 */
@Data
@EqualsAndHashCode(callSuper = true)
@AllArgsConstructor
@NoArgsConstructor
public class OrderQuery extends PageQuery {
    private String orderNo;      //订单号，精确匹配
    private Integer orderStatus; //订单状态，见 OrderStatusEnum，多个状态由业务层按逗号拆分
    private String buyerId;      //买家 ID，管理端使用
    private String sellerId;     //卖家 ID，管理端使用
    private String startTime;    //下单时间区间起点
    private String endTime;      //下单时间区间终点
    private String sort;         //排序方式：latest、amountDesc

    /** 多状态筛选（逗号分隔解析后传入） */
    private java.util.List<Integer> statuses;
}
