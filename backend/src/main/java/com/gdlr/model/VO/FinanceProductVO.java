package com.gdlr.model.VO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

/**
 * 银行融资产品
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class FinanceProductVO {
    private String id;                      //产品 ID
    private String bankId;                  //银行 ID
    private String name;                    //产品名称
    private BigDecimal minAmount;           //额度区间下限，单位元
    private BigDecimal maxAmount;           //额度区间上限，单位元
    private Integer minTerm;                //期限区间下限，单位月
    private Integer maxTerm;                //期限区间上限，单位月
    private BigDecimal interestRate;        //年化利率（%）
    private String guaranteeType;           //担保方式：CREDIT 信用、MORTGAGE 抵押、GUARANTEE 保证
    private List<String> requiredMaterials; //所需材料清单
    private Integer status;                 //状态：1 上架、0 下架
}
