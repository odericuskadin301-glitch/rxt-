package com.gdlr.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.gdlr.Util.IdGenerator;
import com.gdlr.common.api.PageResult;
import com.gdlr.common.exception.BizException;
import com.gdlr.mapper.CartItemMapper;
import com.gdlr.mapper.GoodsMapper;
import com.gdlr.mapper.OrderMapper;
import com.gdlr.mapper.UserAddressMapper;
import com.gdlr.model.DTO.*;
import com.gdlr.model.ENUMS.CartErrorEnum;
import com.gdlr.model.ENUMS.OrderErrorEnum;
import com.gdlr.model.ENUMS.ResultCodeEnum;
import com.gdlr.model.QUERY.OrderQuery;
import com.gdlr.model.VO.OrderCountVO;
import com.gdlr.model.VO.OrderItemVO;
import com.gdlr.model.VO.OrderVO;
import com.gdlr.model.entity.CartItem;
import com.gdlr.model.entity.Goods;
import com.gdlr.model.entity.Order;
import com.gdlr.model.entity.OrderItem;
import com.gdlr.model.entity.UserAddress;
import com.gdlr.security.LoginUser;
import com.gdlr.security.SecurityUtils;
import com.gdlr.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * M09 订单实现：M09-01 ~ M09-12。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private static final int STATUS_PENDING_PAY = 10;
    private static final int STATUS_PENDING_SHIP = 20;
    private static final int STATUS_PENDING_RECEIVE = 30;
    private static final int STATUS_COMPLETED = 40;
    private static final int STATUS_CANCELLED = 90;
    private static final int STATUS_CLOSED = 91;

    private static final int GOODS_ON_SALE = 30;
    private static final int AUDIT_APPROVED = 1;

    private static final int DEFAULT_PAGE_SIZE = 10;
    private static final int MAX_PAGE_SIZE = 100;
    private static final int DEFAULT_PAY_TYPE = 1;

    private static final String SOURCE_CART = "CART";
    private static final String SOURCE_BUY_NOW = "BUY_NOW";
    private static final String ROLE_ADMIN = "ADMIN";

    private final OrderMapper orderMapper;
    private final GoodsMapper goodsMapper;
    private final CartItemMapper cartItemMapper;
    private final UserAddressMapper userAddressMapper;
    private final IdGenerator idGenerator;

    /* ---------------- M09-01 生成订单 ---------------- */

    @Override
    @Transactional(rollbackFor = Exception.class)
    public List<OrderVO> create(OrderCreateForm form) {
        Long buyerId = SecurityUtils.currentUserId();
        UserAddress address = userAddressMapper.findById(parseId(form.getAddressId(), "收货地址 ID"));
        if (address == null || !buyerId.equals(address.getUserId())) {
            throw new BizException(OrderErrorEnum.ADDRESS_INVALID.getCode(),
                    OrderErrorEnum.ADDRESS_INVALID.getDesc());
        }

        String source = form.getSource().trim().toUpperCase();
        if (!SOURCE_CART.equals(source) && !SOURCE_BUY_NOW.equals(source)) {
            throw new BizException(ResultCodeEnum.PARAM_INVALID, "source 仅支持 CART 或 BUY_NOW");
        }

        List<OrderItemForm> requests = new ArrayList<>();
        List<Long> cartItemIds = new ArrayList<>();
        if (SOURCE_CART.equals(source)) {
            List<CartItem> checked = cartItemMapper.listCheckedByUser(buyerId);
            if (checked.isEmpty()) {
                throw new BizException(OrderErrorEnum.CART_EMPTY.getCode(),
                        OrderErrorEnum.CART_EMPTY.getDesc());
            }
            for (CartItem cartItem : checked) {
                OrderItemForm item = new OrderItemForm();
                item.setGoodsId(String.valueOf(cartItem.getGoodsId()));
                item.setQuantity(cartItem.getQuantity());
                requests.add(item);
                cartItemIds.add(cartItem.getId());
            }
        } else {
            if (form.getItems() == null || form.getItems().isEmpty()) {
                throw new BizException(ResultCodeEnum.PARAM_INVALID, "下单商品不能为空");
            }
            requests.addAll(form.getItems());
        }

        // 校验商品、价格、库存，并按卖家分组
        Map<Long, Goods> goodsMap = new LinkedHashMap<>();
        Map<Long, List<OrderItemForm>> grouped = new LinkedHashMap<>();
        for (OrderItemForm request : requests) {
            Long goodsId = parseId(request.getGoodsId(), "商品 ID");
            if (request.getQuantity() == null || request.getQuantity() < 1) {
                throw new BizException(ResultCodeEnum.PARAM_INVALID, "购买数量必须大于 0");
            }
            Goods goods = goodsMap.get(goodsId);
            if (goods == null) {
                goods = goodsMapper.findById(goodsId);
                if (goods == null) {
                    throw new BizException(ResultCodeEnum.PARAM_INVALID, "商品不存在：" + goodsId);
                }
                goodsMap.put(goodsId, goods);
            }
            if (!Integer.valueOf(GOODS_ON_SALE).equals(goods.getGoodsStatus())
                    || !Integer.valueOf(AUDIT_APPROVED).equals(goods.getAuditStatus())) {
                throw new BizException(ResultCodeEnum.PARAM_INVALID, "商品已下架：" + goods.getTitle());
            }
            if (request.getPrice() != null && goods.getPrice() != null
                    && goods.getPrice().compareTo(request.getPrice()) != 0) {
                throw new BizException(OrderErrorEnum.PRICE_CHANGED.getCode(),
                        OrderErrorEnum.PRICE_CHANGED.getDesc());
            }
            int stock = goods.getStock() == null ? 0 : goods.getStock();
            if (request.getQuantity() > stock) {
                throw new BizException(OrderErrorEnum.STOCK_NOT_ENOUGH.getCode(),
                        "商品库存不足：" + goods.getTitle() + "（剩余 " + stock + "）");
            }
            grouped.computeIfAbsent(goods.getSellerId(), key -> new ArrayList<>()).add(request);
        }

        String receiverAddress = joinAddress(address);
        int payType = form.getPayType() == null ? DEFAULT_PAY_TYPE : form.getPayType();
        List<OrderVO> orders = new ArrayList<>();

        for (Map.Entry<Long, List<OrderItemForm>> entry : grouped.entrySet()) {
            Long sellerId = entry.getKey();
            List<OrderItemForm> sellerItems = entry.getValue();

            BigDecimal total = BigDecimal.ZERO;
            for (OrderItemForm request : sellerItems) {
                Goods goods = goodsMap.get(parseId(request.getGoodsId(), "商品 ID"));
                total = total.add(goods.getPrice().multiply(BigDecimal.valueOf(request.getQuantity())));
            }

            Order order = new Order();
            order.setId(idGenerator.nextId());
            order.setOrderNo(generateOrderNo(order.getId()));
            order.setBuyerId(buyerId);
            order.setSellerId(sellerId);
            order.setTotalAmount(total);
            order.setPayAmount(total);
            order.setPayType(payType);
            order.setOrderStatus(STATUS_PENDING_PAY);
            order.setReceiver(address.getReceiver());
            order.setReceiverPhone(address.getPhone());
            order.setReceiverAddress(receiverAddress);
            order.setRemark(trim(form.getRemark()));
            order.setCreateBy(buyerId);
            order.setUpdateBy(buyerId);
            orderMapper.insert(order);

            for (OrderItemForm request : sellerItems) {
                Long goodsId = parseId(request.getGoodsId(), "商品 ID");
                Goods goods = goodsMap.get(goodsId);
                if (goodsMapper.deductStock(goodsId, request.getQuantity()) == 0) {
                    throw new BizException(OrderErrorEnum.STOCK_NOT_ENOUGH.getCode(),
                            "商品库存不足：" + goods.getTitle());
                }
                OrderItem item = new OrderItem();
                item.setId(idGenerator.nextId());
                item.setOrderId(order.getId());
                item.setGoodsId(goodsId);
                item.setTitle(goods.getTitle());
                item.setCoverUrl(goods.getCoverUrl());
                item.setPrice(goods.getPrice());
                item.setQuantity(request.getQuantity());
                item.setAmount(goods.getPrice().multiply(BigDecimal.valueOf(request.getQuantity())));
                item.setCreateBy(buyerId);
                orderMapper.insertItem(item);
            }
            orders.add(detailVo(order.getId()));
        }

        if (SOURCE_CART.equals(source) && !cartItemIds.isEmpty()) {
            cartItemMapper.logicDeleteByUserAndIds(buyerId, cartItemIds);
        }
        return orders;
    }

    /* ---------------- M09-02 订单支付确认 ---------------- */

    @Override
    public OrderVO pay(String id, OrderPayForm form) {
        Long orderId = parseId(id, "订单 ID");
        Order order = requireOrder(orderId);
        LoginUser user = SecurityUtils.currentUser();
        boolean admin = ROLE_ADMIN.equalsIgnoreCase(user.role());
        boolean seller = String.valueOf(order.getSellerId()).equals(user.userId());
        if (!admin && !seller) {
            throw new BizException(OrderErrorEnum.ORDER_NOT_OWNER.getCode(),
                    OrderErrorEnum.ORDER_NOT_OWNER.getDesc());
        }
        if (Integer.valueOf(STATUS_PENDING_SHIP).equals(order.getOrderStatus())) {
            return detailVo(orderId); // 幂等
        }
        if (!Integer.valueOf(STATUS_PENDING_PAY).equals(order.getOrderStatus())) {
            throw new BizException(OrderErrorEnum.ORDER_STATUS_NOT_ALLOWED.getCode(),
                    OrderErrorEnum.ORDER_STATUS_NOT_ALLOWED.getDesc());
        }
        int payType = form.getPayType() == null ? DEFAULT_PAY_TYPE : form.getPayType();
        int affected = orderMapper.updatePaid(orderId, payType, Long.valueOf(user.userId()));
        if (affected == 0) {
            Order latest = orderMapper.findById(orderId);
            if (latest != null && Integer.valueOf(STATUS_PENDING_SHIP).equals(latest.getOrderStatus())) {
                return detailVo(orderId); // 并发确认支付
            }
            throw new BizException(OrderErrorEnum.ORDER_STATUS_NOT_ALLOWED.getCode(),
                    OrderErrorEnum.ORDER_STATUS_NOT_ALLOWED.getDesc());
        }
        return detailVo(orderId);
    }

    /* ---------------- M09-03 我的采购订单 ---------------- */

    @Override
    public PageResult<OrderVO> myPurchasePage(OrderPageForm form) {
        OrderPageForm input = form == null ? new OrderPageForm() : form;
        OrderQuery query = new OrderQuery();
        query.setPageNum(input.getPageNum());
        query.setPageSize(input.getPageSize());
        query.setOrderNo(trim(input.getOrderNo()));
        query.setStatuses(parseStatuses(input.getOrderStatus()));
        query.setBuyerId(String.valueOf(SecurityUtils.currentUserId()));
        return queryPage(query);
    }

    /* ---------------- M09-04 我的销售订单 ---------------- */

    @Override
    public PageResult<OrderVO> mySalePage(OrderPageForm form) {
        OrderPageForm input = form == null ? new OrderPageForm() : form;
        OrderQuery query = new OrderQuery();
        query.setPageNum(input.getPageNum());
        query.setPageSize(input.getPageSize());
        query.setOrderNo(trim(input.getOrderNo()));
        query.setStatuses(parseStatuses(input.getOrderStatus()));
        query.setSellerId(String.valueOf(SecurityUtils.currentUserId()));
        return queryPage(query);
    }

    /* ---------------- M09-05 订单详情 ---------------- */

    @Override
    public OrderVO detail(String id) {
        Long orderId = parseId(id, "订单 ID");
        Order order = requireOrder(orderId);
        LoginUser user = SecurityUtils.currentUser();
        boolean admin = ROLE_ADMIN.equalsIgnoreCase(user.role());
        boolean buyer = String.valueOf(order.getBuyerId()).equals(user.userId());
        boolean seller = String.valueOf(order.getSellerId()).equals(user.userId());
        if (!admin && !buyer && !seller) {
            throw new BizException(OrderErrorEnum.ORDER_NOT_OWNER.getCode(),
                    OrderErrorEnum.ORDER_NOT_OWNER.getDesc());
        }
        return detailVo(orderId);
    }

    /* ---------------- M09-06 取消订单 ---------------- */

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancel(String id, OrderCancelForm form) {
        Long orderId = parseId(id, "订单 ID");
        Order order = requireOrder(orderId);
        LoginUser user = SecurityUtils.currentUser();
        boolean admin = ROLE_ADMIN.equalsIgnoreCase(user.role());
        boolean buyer = String.valueOf(order.getBuyerId()).equals(user.userId());
        boolean seller = String.valueOf(order.getSellerId()).equals(user.userId());
        if (!admin && !buyer && !seller) {
            throw new BizException(OrderErrorEnum.ORDER_NOT_OWNER.getCode(),
                    OrderErrorEnum.ORDER_NOT_OWNER.getDesc());
        }
        if (Integer.valueOf(STATUS_CANCELLED).equals(order.getOrderStatus())) {
            return; // 幂等
        }
        if (!Integer.valueOf(STATUS_PENDING_PAY).equals(order.getOrderStatus())
                && !Integer.valueOf(STATUS_PENDING_SHIP).equals(order.getOrderStatus())) {
            throw new BizException(OrderErrorEnum.ORDER_STATUS_NOT_ALLOWED.getCode(),
                    OrderErrorEnum.ORDER_STATUS_NOT_ALLOWED.getDesc());
        }
        int affected = orderMapper.updateCancelled(orderId, form.getReason(), Long.valueOf(user.userId()));
        if (affected == 0) {
            Order latest = orderMapper.findById(orderId);
            if (latest != null && Integer.valueOf(STATUS_CANCELLED).equals(latest.getOrderStatus())) {
                return; // 并发取消，库存已由另一请求回滚
            }
            throw new BizException(OrderErrorEnum.ORDER_STATUS_NOT_ALLOWED.getCode(),
                    OrderErrorEnum.ORDER_STATUS_NOT_ALLOWED.getDesc());
        }
        for (OrderItemVO item : orderMapper.listItemsByOrderId(orderId)) {
            goodsMapper.restoreStock(Long.valueOf(item.getGoodsId()), item.getQuantity());
        }
    }

    /* ---------------- M09-07 卖家发货 ---------------- */

    @Override
    public OrderVO deliver(String id, OrderDeliverForm form) {
        Long orderId = parseId(id, "订单 ID");
        Order order = requireOrder(orderId);
        LoginUser user = SecurityUtils.currentUser();
        boolean admin = ROLE_ADMIN.equalsIgnoreCase(user.role());
        boolean seller = String.valueOf(order.getSellerId()).equals(user.userId());
        if (!admin && !seller) {
            throw new BizException(OrderErrorEnum.ORDER_NOT_OWNER.getCode(),
                    OrderErrorEnum.ORDER_NOT_OWNER.getDesc());
        }
        if (Integer.valueOf(STATUS_PENDING_RECEIVE).equals(order.getOrderStatus())) {
            return detailVo(orderId); // 幂等
        }
        if (!Integer.valueOf(STATUS_PENDING_SHIP).equals(order.getOrderStatus())) {
            throw new BizException(OrderErrorEnum.ORDER_STATUS_NOT_ALLOWED.getCode(),
                    OrderErrorEnum.ORDER_STATUS_NOT_ALLOWED.getDesc());
        }
        int affected = orderMapper.updateDelivered(orderId, trim(form.getLogisticsNo()),
                Long.valueOf(user.userId()));
        if (affected == 0) {
            Order latest = orderMapper.findById(orderId);
            if (latest != null && Integer.valueOf(STATUS_PENDING_RECEIVE).equals(latest.getOrderStatus())) {
                return detailVo(orderId); // 并发发货
            }
            throw new BizException(OrderErrorEnum.ORDER_STATUS_NOT_ALLOWED.getCode(),
                    OrderErrorEnum.ORDER_STATUS_NOT_ALLOWED.getDesc());
        }
        return detailVo(orderId);
    }

    /* ---------------- M09-08 确认收货 ---------------- */

    @Override
    public OrderVO receive(String id) {
        Long orderId = parseId(id, "订单 ID");
        Order order = requireOrder(orderId);
        LoginUser user = SecurityUtils.currentUser();
        if (!String.valueOf(order.getBuyerId()).equals(user.userId())) {
            throw new BizException(OrderErrorEnum.ORDER_NOT_OWNER.getCode(),
                    OrderErrorEnum.ORDER_NOT_OWNER.getDesc());
        }
        if (Integer.valueOf(STATUS_COMPLETED).equals(order.getOrderStatus())) {
            return detailVo(orderId); // 幂等
        }
        if (!Integer.valueOf(STATUS_PENDING_RECEIVE).equals(order.getOrderStatus())) {
            throw new BizException(OrderErrorEnum.ORDER_STATUS_NOT_ALLOWED.getCode(),
                    OrderErrorEnum.ORDER_STATUS_NOT_ALLOWED.getDesc());
        }
        int affected = orderMapper.updateReceived(orderId, Long.valueOf(user.userId()));
        if (affected == 0) {
            Order latest = orderMapper.findById(orderId);
            if (latest != null && Integer.valueOf(STATUS_COMPLETED).equals(latest.getOrderStatus())) {
                return detailVo(orderId); // 并发确认收货
            }
            throw new BizException(OrderErrorEnum.ORDER_STATUS_NOT_ALLOWED.getCode(),
                    OrderErrorEnum.ORDER_STATUS_NOT_ALLOWED.getDesc());
        }
        return detailVo(orderId);
    }

    /* ---------------- M09-09 完成订单 ---------------- */

    @Override
    public void complete(String id) {
        Long orderId = parseId(id, "订单 ID");
        Order order = requireOrder(orderId);
        LoginUser user = SecurityUtils.currentUser();
        boolean admin = ROLE_ADMIN.equalsIgnoreCase(user.role());
        boolean seller = String.valueOf(order.getSellerId()).equals(user.userId());
        if (!admin && !seller) {
            throw new BizException(OrderErrorEnum.ORDER_NOT_OWNER.getCode(),
                    OrderErrorEnum.ORDER_NOT_OWNER.getDesc());
        }
        if (Integer.valueOf(STATUS_COMPLETED).equals(order.getOrderStatus())) {
            return; // 幂等
        }
        if (!Integer.valueOf(STATUS_PENDING_RECEIVE).equals(order.getOrderStatus())) {
            throw new BizException(OrderErrorEnum.ORDER_STATUS_NOT_ALLOWED.getCode(),
                    OrderErrorEnum.ORDER_STATUS_NOT_ALLOWED.getDesc());
        }
        int affected = orderMapper.updateCompleted(orderId, Long.valueOf(user.userId()));
        if (affected == 0) {
            Order latest = orderMapper.findById(orderId);
            if (latest != null && Integer.valueOf(STATUS_COMPLETED).equals(latest.getOrderStatus())) {
                return; // 并发完成
            }
            throw new BizException(OrderErrorEnum.ORDER_STATUS_NOT_ALLOWED.getCode(),
                    OrderErrorEnum.ORDER_STATUS_NOT_ALLOWED.getDesc());
        }
    }

    /* ---------------- M09-10 我的订单状态数量 ---------------- */

    @Override
    public OrderCountVO myCount(String role) {
        Long userId = SecurityUtils.currentUserId();
        String target = StringUtils.hasText(role) ? role.trim().toUpperCase() : "BUYER";
        List<Map<String, Object>> rows = "SELLER".equals(target)
                ? orderMapper.countBySeller(userId)
                : orderMapper.countByBuyer(userId);

        OrderCountVO vo = new OrderCountVO();
        vo.setToPay(0);
        vo.setToDeliver(0);
        vo.setToReceive(0);
        vo.setCompleted(0);
        vo.setCanceled(0);
        for (Map<String, Object> row : rows) {
            int status = ((Number) row.get("status")).intValue();
            int count = ((Number) row.get("cnt")).intValue();
            if (status == STATUS_PENDING_PAY) {
                vo.setToPay(count);
            } else if (status == STATUS_PENDING_SHIP) {
                vo.setToDeliver(count);
            } else if (status == STATUS_PENDING_RECEIVE) {
                vo.setToReceive(count);
            } else if (status == STATUS_COMPLETED) {
                vo.setCompleted(count);
            } else if (status == STATUS_CANCELLED || status == STATUS_CLOSED) {
                vo.setCanceled(vo.getCanceled() + count);
            }
        }
        return vo;
    }

    /* ---------------- M09-11 平台订单列表 ---------------- */

    @Override
    public PageResult<OrderVO> adminPage(OrderAdminPageForm form) {
        OrderAdminPageForm input = form == null ? new OrderAdminPageForm() : form;
        OrderQuery query = new OrderQuery();
        query.setPageNum(input.getPageNum());
        query.setPageSize(input.getPageSize());
        query.setOrderNo(trim(input.getOrderNo()));
        query.setOrderStatus(input.getOrderStatus());
        query.setStartTime(trim(input.getStartTime()));
        query.setEndTime(trim(input.getEndTime()));
        return queryPage(query);
    }

    /* ---------------- M09-12 平台订单详情 ---------------- */

    @Override
    public OrderVO adminDetail(String id) {
        Long orderId = parseId(id, "订单 ID");
        requireOrder(orderId);
        return detailVo(orderId);
    }

    /* ---------------- 私有辅助 ---------------- */

    private PageResult<OrderVO> queryPage(OrderQuery query) {
        int pageNum = query.getPageNum() == null || query.getPageNum() < 1 ? 1 : query.getPageNum();
        int pageSize = query.getPageSize() == null || query.getPageSize() < 1
                ? DEFAULT_PAGE_SIZE
                : Math.min(query.getPageSize(), MAX_PAGE_SIZE);

        PageHelper.startPage(pageNum, pageSize);
        List<OrderVO> list = orderMapper.search(query);
        PageInfo<OrderVO> pageInfo = new PageInfo<>(list);
        fillItems(pageInfo.getList());

        return new PageResult<>(pageInfo.getTotal(), pageInfo.getPageNum(), pageInfo.getPageSize(),
                pageInfo.getPages(), pageInfo.getList());
    }

    /** 列表批量回填订单明细。 */
    private void fillItems(List<OrderVO> list) {
        if (list == null || list.isEmpty()) {
            return;
        }
        List<Long> orderIds = new ArrayList<>();
        for (OrderVO vo : list) {
            orderIds.add(Long.valueOf(vo.getId()));
        }
        Map<Long, List<OrderItemVO>> grouped = new LinkedHashMap<>();
        for (OrderItemVO item : orderMapper.listItemsByOrderIds(orderIds)) {
            grouped.computeIfAbsent(Long.valueOf(item.getOrderId()), key -> new ArrayList<>()).add(item);
        }
        for (OrderVO vo : list) {
            vo.setItems(grouped.getOrDefault(Long.valueOf(vo.getId()), List.of()));
        }
    }

    private OrderVO detailVo(Long orderId) {
        OrderVO vo = orderMapper.findVoById(orderId);
        if (vo == null) {
            throw new BizException(OrderErrorEnum.ORDER_NOT_FOUND.getCode(),
                    OrderErrorEnum.ORDER_NOT_FOUND.getDesc());
        }
        vo.setItems(orderMapper.listItemsByOrderId(orderId));
        return vo;
    }

    private Order requireOrder(Long orderId) {
        Order order = orderMapper.findById(orderId);
        if (order == null) {
            throw new BizException(OrderErrorEnum.ORDER_NOT_FOUND.getCode(),
                    OrderErrorEnum.ORDER_NOT_FOUND.getDesc());
        }
        return order;
    }

    private String joinAddress(UserAddress address) {
        StringBuilder sb = new StringBuilder();
        append(sb, address.getProvince());
        append(sb, address.getCity());
        append(sb, address.getDistrict());
        append(sb, address.getDetail());
        return sb.toString();
    }

    private void append(StringBuilder sb, String part) {
        if (StringUtils.hasText(part)) {
            sb.append(part);
        }
    }

    private String generateOrderNo(Long id) {
        String date = LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE);
        String idStr = String.valueOf(id);
        String seq = idStr.length() > 6 ? idStr.substring(idStr.length() - 6) : String.format("%06d", id);
        return date + seq;
    }

    private List<Integer> parseStatuses(String raw) {
        if (!StringUtils.hasText(raw)) {
            return null;
        }
        List<Integer> statuses = new ArrayList<>();
        for (String part : raw.split(",")) {
            if (!StringUtils.hasText(part)) {
                continue;
            }
            try {
                statuses.add(Integer.valueOf(part.trim()));
            } catch (NumberFormatException e) {
                throw new BizException(ResultCodeEnum.PARAM_INVALID, "订单状态不合法：" + part);
            }
        }
        return statuses.isEmpty() ? null : statuses;
    }

    private Long parseId(String id, String label) {
        if (!StringUtils.hasText(id)) {
            throw new BizException(ResultCodeEnum.PARAM_INVALID, label + "不能为空");
        }
        try {
            return Long.valueOf(id.trim());
        } catch (NumberFormatException e) {
            throw new BizException(ResultCodeEnum.PARAM_INVALID, label + "不合法");
        }
    }

    private String trim(String value) {
        return value == null ? null : value.trim();
    }
}
