package com.gdlr.model.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 融资申请表
 * <p>
 * 对应数据库表：t_finance_apply
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class FinanceApply {

    private Long id;                    // 主键
    private String financeNo;           // 融资编号：RZ + yyyyMMdd + 5 位序列
    private Long applicantId;           // 申请人 ID
    private Long bankId;                // 受理银行 ID
    private Long productId;             // 融资产品 ID：可为空，表示自选方案
    private BigDecimal amount;          // 申请金额
    private Integer term;               // 申请期限：单位月
    private String purpose;             // 资金用途
    private Integer financeStatus;      // 融资状态：10 草稿、20 待审核、30 补充材料、40 通过、50 拒绝、60 已放款、90 撤回
    private String auditRemark;         // 审核意见
    private BigDecimal approvedAmount;  // 批准金额：审核通过时填写
    private Integer approvedTerm;       // 批准期限：单位月
    private LocalDateTime submittedAt;  // 提交时间
    private LocalDateTime reviewedAt;   // 审核时间
    private Long createBy;              // 创建人：关联 t_user.id，系统任务为 0
    private LocalDateTime createTime;   // 创建时间
    private Long updateBy;              // 更新人
    private LocalDateTime updateTime;   // 更新时间：更新时自动刷新
    private Integer deleted;            // 逻辑删除：0 正常、1 已删除
}
