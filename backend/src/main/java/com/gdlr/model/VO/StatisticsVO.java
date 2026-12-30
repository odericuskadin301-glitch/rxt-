package com.gdlr.model.VO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

/**
 * 平台/银行统计概览
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class StatisticsVO {
    private Integer userCount;                           //用户总数（银行端为 null）
    private Integer goodsCount;                          //商品总数
    private Integer demandCount;                         //求购需求总数
    private Integer orderCount;                          //订单总数
    private Integer financeCount;                        //融资申请总数
    private Integer pendingAuditCount;                   //待审核内容数（管理端）
    private Integer pendingFinanceCount;                 //待审核融资数（银行端）
    private Integer todayOrderCount;                     //今日订单数
    private BigDecimal monthFinanceAmount;               //本月融资申请金额
    private List<StatusDistribution> statusDistribution; //状态分布 [{status, name, count}]
    private List<TrendPoint> trend;                      //近 7 日趋势 [{date, orderCount, financeAmount}]

    /**
     * 状态分布项
     */
    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class StatusDistribution {
        private Integer status;                          //状态码
        private String name;                             //状态名称
        private Integer count;                           //数量
    }

    /**
     * 趋势数据点
     */
    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class TrendPoint {
        private String date;                             //日期
        private Integer orderCount;                      //当日订单数
        private BigDecimal financeAmount;                //当日融资申请金额
    }
}
