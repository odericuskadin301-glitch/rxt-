package com.gdlr.model.VO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 融资审核进度记录
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class FinanceProgressVO {
    private String id;           //记录 ID
    private String financeId;    //融资 ID
    private Integer fromStatus;  //变更前状态
    private Integer toStatus;    //变更后状态
    private String opinion;      //处理意见
    private String operatorId;   //操作人 ID
    private String operatorName; //操作人姓名
    private String operatorRole; //操作人角色
    private String createdAt;    //操作时间
}
