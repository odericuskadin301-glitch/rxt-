package com.gdlr.controller;

import com.gdlr.common.api.Result;
import com.gdlr.model.VO.RegionVO;
import com.gdlr.service.RegionService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * M13-05 地区树。
 */
@RestController
@RequestMapping("/api/regions")
@RequiredArgsConstructor
public class RegionController {

    private final RegionService regionService;

    //登录用户 M13-05 地区树
    @GetMapping("/tree")
    public Result<List<RegionVO>> tree(@RequestParam(value = "parentId", required = false) String parentId) {
        return Result.ok(regionService.tree(parentId));
    }
}
