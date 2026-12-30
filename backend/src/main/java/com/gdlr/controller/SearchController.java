package com.gdlr.controller;

import com.gdlr.common.api.PageResult;
import com.gdlr.common.api.Result;
import com.gdlr.model.DTO.SearchForm;
import com.gdlr.model.VO.SearchResultVO;
import com.gdlr.service.SearchService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * M13-06 全站搜索。
 */
@RestController
@RequestMapping("/api/search")
@RequiredArgsConstructor
public class SearchController {

    private final SearchService searchService;

    //匿名 M13-06 全站搜索
    @GetMapping
    public Result<PageResult<SearchResultVO>> search(SearchForm form) {
        return Result.ok(searchService.search(form));
    }
}
