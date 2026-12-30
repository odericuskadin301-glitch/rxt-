package com.gdlr.model.QUERY;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * 商品/货源查询条件
 */
@Data
@EqualsAndHashCode(callSuper = true)
@AllArgsConstructor
@NoArgsConstructor
public class GoodsQuery extends PageQuery {
    private String keyword;      //关键字，匹配标题、描述、产地
    private String categoryId;   //分类 ID，含子分类
    private BigDecimal minPrice; //价格区间下限，单位元
    private BigDecimal maxPrice; //价格区间上限，单位元
    private String origin;       //产地，模糊匹配
    private Integer goodsStatus; //商品状态，见 GoodsStatusEnum
    private Integer auditStatus; //审核状态，见 AuditStatusEnum，管理端使用
    private String sellerId;     //发布者 ID，管理端使用
    private Boolean onlyMine;    //仅查询本人数据，等价于 /my 系列接口
    private String startTime;    //发布时间区间起点，yyyy-MM-dd HH:mm:ss
    private String endTime;      //发布时间区间终点，yyyy-MM-dd HH:mm:ss
    private String sort;         //排序方式：latest 最新、priceAsc 价格升序、priceDesc 价格降序、hot 热度

    /** 分类 ID 集合（含子分类），由 Service 展开后传入 Mapper */
    private java.util.List<Long> categoryIds;
    /** true 时仅查询已上架且审核通过的商品，供匿名浏览接口使用 */
    private Boolean publicOnly;
}
