package com.gdlr.controller;

import com.gdlr.common.api.PageResult;
import com.gdlr.common.api.Result;
import com.gdlr.model.DTO.*;
import com.gdlr.model.VO.OrderCountVO;
import com.gdlr.model.VO.OrderVO;
import com.gdlr.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {
    private final OrderService orderService;

    //登录用户 M09-01 生成订单
    @PostMapping
    public Result<List<OrderVO>> create(@Valid @RequestBody OrderCreateForm form) {
        return Result.ok(orderService.create(form));
    }

    //登录用户 M09-02 订单支付确认
    @PutMapping("/{id}/pay")
    public Result<OrderVO> pay(@PathVariable("id") String id, @RequestBody(required = false) OrderPayForm form) {
        return Result.ok(orderService.pay(id, form == null ? new OrderPayForm() : form));
    }

    //登录用户 M09-03 我的采购订单
    @GetMapping("/my/purchase/page")
    public Result<PageResult<OrderVO>> myPurchasePage(OrderPageForm form) {
        return Result.ok(orderService.myPurchasePage(form));
    }

    //登录用户 M09-04 我的销售订单
    @GetMapping("/my/sale/page")
    public Result<PageResult<OrderVO>> mySalePage(OrderPageForm form) {
        return Result.ok(orderService.mySalePage(form));
    }

    //登录用户 M09-10 我的订单状态数量
    @GetMapping("/my/count")
    public Result<OrderCountVO> myCount(@RequestParam(value = "role", required = false) String role) {
        return Result.ok(orderService.myCount(role));
    }

    //登录用户/ADMIN M09-05 订单详情
    @GetMapping("/{id}")
    public Result<OrderVO> detail(@PathVariable("id") String id) {
        return Result.ok(orderService.detail(id));
    }

    //登录用户/ADMIN M09-06 取消订单
    @PutMapping("/{id}/cancel")
    public Result<Object> cancel(@PathVariable("id") String id, @Valid @RequestBody OrderCancelForm form) {
        orderService.cancel(id, form);
        return Result.ok(null);
    }

    //登录用户 M09-07 卖家发货
    @PutMapping("/{id}/deliver")
    public Result<OrderVO> deliver(@PathVariable("id") String id,
                                   @RequestBody(required = false) OrderDeliverForm form) {
        return Result.ok(orderService.deliver(id, form == null ? new OrderDeliverForm() : form));
    }

    //登录用户 M09-08 确认收货
    @PutMapping("/{id}/receive")
    public Result<OrderVO> receive(@PathVariable("id") String id) {
        return Result.ok(orderService.receive(id));
    }

    //登录用户/系统 M09-09 完成订单
    @PutMapping("/{id}/complete")
    public Result<Object> complete(@PathVariable("id") String id) {
        orderService.complete(id);
        return Result.ok(null);
    }
}
