package com.gdlr.model.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 订单明细表
 * <p>
 * 对应数据库表：t_order_item
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderItem {

    private Long id;                   // 主键
    private Long orderId;              // 订单 ID
    private Long goodsId;              // 商品 ID
    private String title;              // 商品标题：下单时快照
    private String coverUrl;           // 商品封面：下单时快照
    private BigDecimal price;          // 成交单价
    private Integer quantity;          // 数量
    private BigDecimal amount;         // 小计金额
    private Long createBy;             // 创建人：关联 t_user.id，系统任务为 0
    private LocalDateTime createTime;  // 创建时间
    private Long updateBy;             // 更新人
    private LocalDateTime updateTime;  // 更新时间：更新时自动刷新
    private Integer deleted;           // 逻辑删除：0 正常、1 已删除
}
