package com.gdlr.model.VO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 首页聚合数据
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class HomeOverviewVO {
    private List<Banner> banners;                 //轮播图 [{imageUrl, linkUrl, title}]
    private List<GoodsVO> hotGoods;               //热门商品，最多 8 条
    private List<GoodsVO> latestGoods;            //最新商品，最多 8 条
    private List<DemandVO> hotDemands;            //热门求购，最多 6 条
    private List<KnowledgeVO> recommendKnowledge; //推荐知识，最多 4 条
    private List<ExpertVO> experts;               //推荐专家，最多 4 条

    /**
     * 轮播图
     */
    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class Banner {
        private String imageUrl;                  //图片地址
        private String linkUrl;                   //跳转地址
        private String title;                     //标题
    }
}
