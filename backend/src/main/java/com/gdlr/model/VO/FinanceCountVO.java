package com.gdlr.model.VO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 融资各状态数量
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class FinanceCountVO {
    private Integer draft;      //草稿
    private Integer pending;    //待审核
    private Integer supplement; //补充材料
    private Integer approved;   //审核通过
    private Integer rejected;   //审核拒绝
    private Integer loaned;     //已放款
    private Integer withdrawn;  //已撤回
}
