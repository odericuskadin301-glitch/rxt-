package com.gdlr.model.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 商品货源表
 * <p>
 * 对应数据库表：t_goods
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Goods {

    private Long id;                   // 主键
    private String title;              // 商品标题
    private Long categoryId;           // 分类 ID
    private String coverUrl;           // 封面图
    private BigDecimal price;          // 单价：单位元
    private String unit;               // 计价单位：斤/公斤/箱/吨
    private Integer stock;             // 库存数量：下单扣减，取消回滚
    private String origin;             // 产地
    private String description;        // 商品描述
    private String attributes;         // 扩展属性：按分类模板填写
    private Integer goodsStatus;       // 商品状态：10 草稿、20 待审核、30 上架、40 下架、50 驳回
    private Integer auditStatus;       // 审核状态：0 待审核、1 通过、2 驳回
    private String auditRemark;        // 审核意见
    private Long auditBy;              // 审核人
    private LocalDateTime auditTime;   // 审核时间
    private Integer viewCount;         // 浏览量
    private Long sellerId;             // 卖家 ID：关联 t_user.id
    private Long createBy;             // 创建人：关联 t_user.id，系统任务为 0
    private LocalDateTime createTime;  // 创建时间
    private Long updateBy;             // 更新人
    private LocalDateTime updateTime;  // 更新时间：更新时自动刷新
    private Integer deleted;           // 逻辑删除：0 正常、1 已删除
}
