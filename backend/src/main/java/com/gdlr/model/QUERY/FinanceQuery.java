package com.gdlr.model.QUERY;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * 融资申请查询条件
 */
@Data
@EqualsAndHashCode(callSuper = true)
@AllArgsConstructor
@NoArgsConstructor
public class FinanceQuery extends PageQuery {
    private String keyword;        //融资编号或申请人姓名
    private Integer financeStatus; //融资状态，见 FinanceStatusEnum
    private String bankId;         //银行 ID
    private String applicantId;    //申请人 ID
    private BigDecimal minAmount;  //申请金额区间下限
    private BigDecimal maxAmount;  //申请金额区间上限
    private String startTime;      //申请时间区间起点
    private String endTime;        //申请时间区间终点
    private String sort;           //排序方式：latest、amountDesc
}
