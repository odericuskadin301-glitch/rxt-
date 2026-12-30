package com.gdlr.model.VO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * 购物车项
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class CartItemVO {
    private String id;            //购物车项 ID
    private String goodsId;       //商品 ID
    private String title;         //商品标题
    private String coverUrl;      //商品封面
    private BigDecimal price;     //当前单价
    private String unit;          //计价单位
    private Integer stock;        //当前库存
    private Integer quantity;     //购买数量
    private Boolean checked;      //是否勾选结算
    private String sellerId;      //卖家 ID
    private String sellerName;    //卖家昵称
    private Boolean valid;        //是否有效（下架/删除后为 false）
    private String invalidReason; //失效原因
}
