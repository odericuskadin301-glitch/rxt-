package com.gdlr.service;

import com.gdlr.model.VO.HomeOverviewVO;

/**
 * M13-07 首页聚合数据。
 */
public interface HomeService {

    /** 一次返回首页所需轮播图、热门/最新商品、热门求购、推荐知识与推荐专家。 */
    HomeOverviewVO overview();
}
