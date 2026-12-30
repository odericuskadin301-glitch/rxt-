package com.gdlr.model.VO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

/**
 * 智能匹配结果
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class MatchVO {
    private String financeId;       //融资申请 ID
    private String financeNo;       //融资编号
    private String applicantName;   //申请人/农户姓名
    private String bankId;          //推荐银行 ID
    private String bankName;        //推荐银行
    private BigDecimal amount;      //申请金额
    private Integer term;           //期限（月）
    private String purpose;         //资金用途
    private BigDecimal matchScore;  //匹配度，0-100
    private List<String> matchTags; //匹配依据标签，如“同为水稻种植户”“金额区间相符”
    private String createdAt;       //申请时间
}
