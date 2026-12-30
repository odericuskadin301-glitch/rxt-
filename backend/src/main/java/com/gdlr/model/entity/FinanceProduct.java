package com.gdlr.model.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 融资产品表
 * <p>
 * 对应数据库表：t_finance_product
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class FinanceProduct {

    private Long id;                   // 主键
    private Long bankId;               // 银行 ID
    private String name;               // 产品名称
    private BigDecimal minAmount;      // 最低额度
    private BigDecimal maxAmount;      // 最高额度
    private Integer minTerm;           // 最短期限：单位月
    private Integer maxTerm;           // 最长期限：单位月
    private BigDecimal interestRate;   // 年化利率：百分比
    private String guaranteeType;      // 担保方式：CREDIT/MORTGAGE/GUARANTEE
    private String requiredMaterials;  // 所需材料：JSON 数组
    private Integer status;            // 状态：0 下架、1 上架
    private Long createBy;             // 创建人：关联 t_user.id，系统任务为 0
    private LocalDateTime createTime;  // 创建时间
    private Long updateBy;             // 更新人
    private LocalDateTime updateTime;  // 更新时间：更新时自动刷新
    private Integer deleted;           // 逻辑删除：0 正常、1 已删除
}
