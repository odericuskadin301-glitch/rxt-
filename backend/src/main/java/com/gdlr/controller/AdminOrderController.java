package com.gdlr.controller;

import com.gdlr.common.api.PageResult;
import com.gdlr.common.api.Result;
import com.gdlr.model.DTO.OrderAdminPageForm;
import com.gdlr.model.VO.OrderVO;
import com.gdlr.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * M09-11 / M09-12：平台订单管理
 */
@RestController
@RequestMapping("/api/admin/orders")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminOrderController {
    private final OrderService orderService;

    //ADMIN M09-11 平台订单列表
    @GetMapping("/page")
    public Result<PageResult<OrderVO>> page(OrderAdminPageForm form) {
        return Result.ok(orderService.adminPage(form));
    }

    //ADMIN M09-12 平台订单详情
    @GetMapping("/{id}")
    public Result<OrderVO> detail(@PathVariable("id") String id) {
        return Result.ok(orderService.adminDetail(id));
    }
}
