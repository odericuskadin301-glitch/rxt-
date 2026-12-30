package com.gdlr.model.VO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

/**
 * 融资申请详情
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class FinanceVO {
    private String id;                         //融资 ID
    private String financeNo;                  //融资编号
    private String applicantId;                //申请人 ID
    private String applicantName;              //申请人姓名
    private String applicantPhone;             //申请人电话
    private String bankId;                     //受理银行 ID
    private String bankName;                   //银行名称
    private String productId;                  //融资产品 ID
    private String productName;                //产品名称
    private BigDecimal amount;                 //申请金额，单位元
    private Integer term;                      //申请期限，单位月
    private String purpose;                    //资金用途
    private Integer financeStatus;             //融资状态，见 FinanceStatusEnum
    private String auditRemark;                //银行审核意见
    private List<FinanceMaterialVO> materials; //材料清单
    private List<FinanceProgressVO> progress;  //审核进度，详情接口返回
    private String submittedAt;                //提交时间
    private String reviewedAt;                 //审核时间
    private String createdAt;                  //创建时间
}
