package com.gdlr.controller;

import com.gdlr.common.api.Result;
import com.gdlr.model.VO.DictItemVO;
import com.gdlr.service.DictService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * M13-04 字典查询。
 */
@RestController
@RequestMapping("/api/dictionaries")
@RequiredArgsConstructor
public class DictController {

    private final DictService dictService;

    //登录用户 M13-04 字典查询
    @GetMapping("/{type}")
    public Result<List<DictItemVO>> items(@PathVariable("type") String type) {
        return Result.ok(dictService.items(type));
    }
}
