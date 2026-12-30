package com.gdlr.service;

import com.gdlr.common.api.PageResult;
import com.gdlr.model.DTO.*;
import com.gdlr.model.VO.OrderCountVO;
import com.gdlr.model.VO.OrderVO;
import jakarta.validation.Valid;

import java.util.List;

/**
 * M09 订单（M09-01 ~ M09-12）。
 */
public interface OrderService {
    List<OrderVO> create(@Valid OrderCreateForm form);

    OrderVO pay(String id, OrderPayForm form);

    PageResult<OrderVO> myPurchasePage(OrderPageForm form);

    PageResult<OrderVO> mySalePage(OrderPageForm form);

    OrderVO detail(String id);

    void cancel(String id, OrderCancelForm form);

    OrderVO deliver(String id, OrderDeliverForm form);

    OrderVO receive(String id);

    void complete(String id);

    OrderCountVO myCount(String role);

    PageResult<OrderVO> adminPage(OrderAdminPageForm form);

    OrderVO adminDetail(String id);
}
