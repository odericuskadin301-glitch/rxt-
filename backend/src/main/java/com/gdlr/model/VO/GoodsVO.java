package com.gdlr.model.VO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 商品/货源详情
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class GoodsVO {
    private String id;                      //商品 ID
    private String title;                   //商品标题
    private String categoryId;              //分类 ID
    private String categoryName;            //分类名称
    private String coverUrl;                //封面图地址
    private List<String> images;            //图片列表，最多 9 张
    private BigDecimal price;               //单价，单位元
    private String unit;                    //计价单位，如 斤、箱、吨
    private Integer stock;                  //库存数量
    private String origin;                  //产地
    private String description;             //商品描述
    private Map<String, Object> attributes; //分类扩展属性，如 {"规格": "5kg/箱"}
    private Integer goodsStatus;            //商品状态，见 GoodsStatusEnum
    private Integer auditStatus;            //审核状态，见 AuditStatusEnum
    private String auditRemark;             //审核意见（驳回原因）
    private Integer viewCount;              //浏览量
    private String sellerId;                //发布者 ID
    private String sellerName;              //发布者昵称
    private String sellerAvatar;            //发布者头像
    private String createdAt;               //发布时间
    private String updatedAt;               //更新时间
}
