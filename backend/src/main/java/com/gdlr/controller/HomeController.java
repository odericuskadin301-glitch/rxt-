package com.gdlr.controller;

import com.gdlr.common.api.Result;
import com.gdlr.model.VO.HomeOverviewVO;
import com.gdlr.service.HomeService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * M13-07 首页聚合数据。
 */
@RestController
@RequestMapping("/api/home")
@RequiredArgsConstructor
public class HomeController {

    private final HomeService homeService;

    //匿名 M13-07 首页聚合数据
    @GetMapping
    public Result<HomeOverviewVO> overview() {
        return Result.ok(homeService.overview());
    }
}
