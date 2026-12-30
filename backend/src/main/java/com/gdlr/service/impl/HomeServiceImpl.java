package com.gdlr.service.impl;

import com.gdlr.mapper.BannerMapper;
import com.gdlr.model.DTO.DemandRecommendForm;
import com.gdlr.model.DTO.ExpertPageForm;
import com.gdlr.model.DTO.GoodsPageForm;
import com.gdlr.model.DTO.GoodsRecommendForm;
import com.gdlr.model.DTO.KnowledgeRecommendForm;
import com.gdlr.model.VO.HomeOverviewVO;
import com.gdlr.service.DemandService;
import com.gdlr.service.ExpertService;
import com.gdlr.service.GoodsService;
import com.gdlr.service.HomeService;
import com.gdlr.service.KnowledgeService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * M13-07 首页聚合实现：复用各业务模块的推荐与分页查询，减少首屏请求次数。
 */
@Service
@RequiredArgsConstructor
public class HomeServiceImpl implements HomeService {

    private static final int BANNER_LIMIT = 5;
    private static final int HOT_GOODS_LIMIT = 8;
    private static final int LATEST_GOODS_LIMIT = 8;
    private static final int HOT_DEMAND_LIMIT = 6;
    private static final int KNOWLEDGE_LIMIT = 4;
    private static final int EXPERT_LIMIT = 4;

    private final BannerMapper bannerMapper;
    private final GoodsService goodsService;
    private final DemandService demandService;
    private final KnowledgeService knowledgeService;
    private final ExpertService expertService;

    @Override
    public HomeOverviewVO overview() {
        HomeOverviewVO vo = new HomeOverviewVO();

        List<HomeOverviewVO.Banner> banners = bannerMapper.listEnabled(BANNER_LIMIT).stream()
                .map(banner -> new HomeOverviewVO.Banner(
                        banner.getImageUrl(), banner.getLinkUrl(), banner.getTitle()))
                .toList();
        vo.setBanners(banners);

        GoodsRecommendForm hotGoodsForm = new GoodsRecommendForm();
        hotGoodsForm.setType("hot");
        hotGoodsForm.setLimit(HOT_GOODS_LIMIT);
        vo.setHotGoods(goodsService.recommend(hotGoodsForm));

        GoodsPageForm latestGoodsForm = new GoodsPageForm();
        latestGoodsForm.setPageNum(1);
        latestGoodsForm.setPageSize(LATEST_GOODS_LIMIT);
        vo.setLatestGoods(goodsService.page(latestGoodsForm).getList());

        DemandRecommendForm demandForm = new DemandRecommendForm();
        demandForm.setLimit(HOT_DEMAND_LIMIT);
        vo.setHotDemands(demandService.recommend(demandForm));

        KnowledgeRecommendForm knowledgeForm = new KnowledgeRecommendForm();
        knowledgeForm.setLimit(KNOWLEDGE_LIMIT);
        vo.setRecommendKnowledge(knowledgeService.recommend(knowledgeForm));

        ExpertPageForm expertForm = new ExpertPageForm();
        expertForm.setPageNum(1);
        expertForm.setPageSize(EXPERT_LIMIT);
        expertForm.setSort("ratingDesc");
        vo.setExperts(expertService.page(expertForm).getList());

        return vo;
    }
}
