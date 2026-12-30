package com.gdlr.model.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 购物车表
 * <p>
 * 对应数据库表：t_cart_item
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CartItem {

    private Long id;                   // 主键
    private Long userId;               // 用户 ID
    private Long goodsId;              // 商品 ID
    private Integer quantity;          // 数量
    private Integer checked;           // 是否勾选
    private Long createBy;             // 创建人：关联 t_user.id，系统任务为 0
    private LocalDateTime createTime;  // 创建时间
    private Long updateBy;             // 更新人
    private LocalDateTime updateTime;  // 更新时间：更新时自动刷新
    private Integer deleted;           // 逻辑删除：0 正常、1 已删除
}
