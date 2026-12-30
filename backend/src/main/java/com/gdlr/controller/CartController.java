package com.gdlr.controller;

import com.gdlr.common.api.Result;
import com.gdlr.model.DTO.CartAddForm;
import com.gdlr.model.DTO.CartBatchDeleteForm;
import com.gdlr.model.DTO.CartUpdateForm;
import com.gdlr.model.VO.CartItemVO;
import com.gdlr.service.CartService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/cart")
@RequiredArgsConstructor
public class CartController {
    private final CartService cartService;

    //登录用户 M08-01 加入购物车
    @PostMapping("/items")
    public Result<CartItemVO> add(@Valid @RequestBody CartAddForm form) {
        return Result.ok(cartService.add(form));
    }

    //登录用户 M08-02 购物车列表
    @GetMapping("/items")
    public Result<List<CartItemVO>> list() {
        return Result.ok(cartService.list());
    }

    //登录用户 M08-03 购物车数量
    @GetMapping("/count")
    public Result<Integer> count() {
        return Result.ok(cartService.count());
    }

    //登录用户 M08-04 修改购物车项
    @PutMapping("/items/{id}")
    public Result<CartItemVO> update(@PathVariable("id") String id, @Valid @RequestBody CartUpdateForm form) {
        return Result.ok(cartService.update(id, form));
    }

    //登录用户 M08-05 删除购物车项
    @DeleteMapping("/items/{id}")
    public Result<Object> delete(@PathVariable("id") String id) {
        cartService.delete(id);
        return Result.ok(null);
    }

    //登录用户 M08-06 批量删除购物车项
    @DeleteMapping("/items")
    public Result<Integer> batchDelete(@Valid @RequestBody CartBatchDeleteForm form) {
        return Result.ok(cartService.batchDelete(form));
    }

    //登录用户 M08-07 清空购物车
    @DeleteMapping
    public Result<Object> clear() {
        cartService.clear();
        return Result.ok(null);
    }
}
