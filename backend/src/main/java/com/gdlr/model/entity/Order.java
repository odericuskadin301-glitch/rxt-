package com.gdlr.model.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 订单表
 * <p>
 * 对应数据库表：t_order
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Order {

    private Long id;                    // 主键
    private String orderNo;             // 订单号：yyyyMMdd + 6 位序列
    private Long buyerId;               // 买家 ID
    private Long sellerId;              // 卖家 ID
    private BigDecimal totalAmount;     // 商品总额：单位元
    private BigDecimal payAmount;       // 应付金额
    private Integer payType;            // 支付方式：1 线下付款、2 在线支付（扩展）
    private Integer orderStatus;        // 订单状态：10 待支付、20 待发货、30 待收货、40 完成、90 取消、91 关闭
    private String receiver;            // 收货人
    private String receiverPhone;       // 收货电话
    private String receiverAddress;     // 收货地址：下单时快照
    private String remark;              // 买家备注
    private String logisticsNo;         // 物流单号：扩展字段
    private LocalDateTime paidAt;       // 支付时间
    private LocalDateTime deliveredAt;  // 发货时间
    private LocalDateTime receivedAt;   // 收货时间
    private String cancelReason;        // 取消原因
    private Long createBy;              // 创建人：关联 t_user.id，系统任务为 0
    private LocalDateTime createTime;   // 创建时间
    private Long updateBy;              // 更新人
    private LocalDateTime updateTime;   // 更新时间：更新时自动刷新
    private Integer deleted;            // 逻辑删除：0 正常、1 已删除
}
