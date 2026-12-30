package com.gdlr.service.impl;

import com.gdlr.Util.IdGenerator;
import com.gdlr.common.exception.BizException;
import com.gdlr.mapper.CartItemMapper;
import com.gdlr.mapper.GoodsMapper;
import com.gdlr.model.DTO.CartAddForm;
import com.gdlr.model.DTO.CartBatchDeleteForm;
import com.gdlr.model.DTO.CartUpdateForm;
import com.gdlr.model.ENUMS.CartErrorEnum;
import com.gdlr.model.ENUMS.GoodsErrorEnum;
import com.gdlr.model.ENUMS.ResultCodeEnum;
import com.gdlr.model.VO.CartItemVO;
import com.gdlr.model.entity.CartItem;
import com.gdlr.model.entity.Goods;
import com.gdlr.security.SecurityUtils;
import com.gdlr.service.CartService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * M08 购物车实现：M08-01 ~ M08-07。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CartServiceImpl implements CartService {

    private static final int MAX_QUANTITY = 999;
    private static final int MAX_BATCH_SIZE = 100;
    private static final int STATUS_ON_SALE = 30;
    private static final int AUDIT_APPROVED = 1;

    private final CartItemMapper cartItemMapper;
    private final GoodsMapper goodsMapper;
    private final IdGenerator idGenerator;

    /* ---------------- M08-01 加入购物车 ---------------- */

    @Override
    public CartItemVO add(CartAddForm form) {
        Long userId = SecurityUtils.currentUserId();
        Long goodsId = parseId(form.getGoodsId(), "商品 ID");
        Goods goods = goodsMapper.findById(goodsId);
        if (goods == null) {
            throw new BizException(GoodsErrorEnum.GOODS_NOT_FOUND.getCode(),
                    GoodsErrorEnum.GOODS_NOT_FOUND.getDesc());
        }
        if (!isOnSale(goods)) {
            throw new BizException(CartErrorEnum.GOODS_OFF_SALE_FOR_CART.getCode(),
                    CartErrorEnum.GOODS_OFF_SALE_FOR_CART.getDesc());
        }

        int quantity = form.getQuantity();
        CartItem existing = cartItemMapper.findByUserAndGoods(userId, goodsId);
        if (existing != null) {
            int merged = (existing.getQuantity() == null ? 0 : existing.getQuantity()) + quantity;
            if (merged > MAX_QUANTITY) {
                throw new BizException(CartErrorEnum.CART_QUANTITY_EXCEED_STOCK.getCode(),
                        "购物车商品数量不能超过 " + MAX_QUANTITY);
            }
            checkStock(goods, merged);
            cartItemMapper.updateQuantity(existing.getId(), merged, userId);
            return cartItemMapper.findVoById(existing.getId());
        }

        checkStock(goods, quantity);
        // 唯一键不含 deleted：复用已删除的旧行，避免再次加入同一商品时唯一键冲突
        CartItem removed = cartItemMapper.findAnyByUserAndGoods(userId, goodsId);
        if (removed != null) {
            cartItemMapper.restore(removed.getId(), quantity, userId);
            return cartItemMapper.findVoById(removed.getId());
        }
        CartItem item = new CartItem();
        item.setId(idGenerator.nextId());
        item.setUserId(userId);
        item.setGoodsId(goodsId);
        item.setQuantity(quantity);
        item.setChecked(1);
        item.setCreateBy(userId);
        item.setUpdateBy(userId);
        cartItemMapper.insert(item);

        return cartItemMapper.findVoById(item.getId());
    }

    /* ---------------- M08-02 购物车列表 ---------------- */

    @Override
    public List<CartItemVO> list() {
        return cartItemMapper.listByUser(SecurityUtils.currentUserId());
    }

    /* ---------------- M08-03 购物车数量 ---------------- */

    @Override
    public Integer count() {
        return cartItemMapper.countValidQuantity(SecurityUtils.currentUserId());
    }

    /* ---------------- M08-04 修改购物车项 ---------------- */

    @Override
    public CartItemVO update(String id, CartUpdateForm form) {
        Long userId = SecurityUtils.currentUserId();
        Long itemId = parseId(id, "购物车项 ID");
        CartItem item = cartItemMapper.findById(itemId);
        if (item == null) {
            throw new BizException(CartErrorEnum.CART_ITEM_NOT_FOUND.getCode(),
                    CartErrorEnum.CART_ITEM_NOT_FOUND.getDesc());
        }
        if (!userId.equals(item.getUserId())) {
            throw new BizException(CartErrorEnum.CART_ITEM_NOT_OWNER.getCode(),
                    CartErrorEnum.CART_ITEM_NOT_OWNER.getDesc());
        }

        if (form.getQuantity() != null) {
            Goods goods = goodsMapper.findById(item.getGoodsId());
            if (goods != null) {
                checkStock(goods, form.getQuantity());
            }
            cartItemMapper.updateQuantity(itemId, form.getQuantity(), userId);
        }
        if (form.getChecked() != null) {
            cartItemMapper.updateChecked(itemId, form.getChecked() ? 1 : 0, userId);
        }
        return cartItemMapper.findVoById(itemId);
    }

    /* ---------------- M08-05 删除购物车项 ---------------- */

    @Override
    public void delete(String id) {
        Long userId = SecurityUtils.currentUserId();
        Long itemId = parseId(id, "购物车项 ID");
        CartItem item = cartItemMapper.findById(itemId);
        if (item == null) {
            throw new BizException(CartErrorEnum.CART_ITEM_NOT_FOUND.getCode(),
                    CartErrorEnum.CART_ITEM_NOT_FOUND.getDesc());
        }
        if (!userId.equals(item.getUserId())) {
            throw new BizException(CartErrorEnum.CART_ITEM_NOT_OWNER.getCode(),
                    CartErrorEnum.CART_ITEM_NOT_OWNER.getDesc());
        }
        cartItemMapper.logicDelete(itemId);
    }

    /* ---------------- M08-06 批量删除购物车项 ---------------- */

    @Override
    public Integer batchDelete(CartBatchDeleteForm form) {
        Long userId = SecurityUtils.currentUserId();
        Set<Long> idSet = new LinkedHashSet<>();
        for (String raw : form.getIds()) {
            idSet.add(parseId(raw, "购物车项 ID"));
        }
        if (idSet.size() > MAX_BATCH_SIZE) {
            throw new BizException(ResultCodeEnum.PARAM_INVALID, "一次最多删除 " + MAX_BATCH_SIZE + " 项");
        }
        if (idSet.isEmpty()) {
            return 0;
        }
        List<Long> ids = new ArrayList<>(idSet);
        int owned = cartItemMapper.countOwnedByIds(userId, ids);
        if (owned != ids.size()) {
            throw new BizException(CartErrorEnum.CART_ITEM_NOT_OWNER.getCode(),
                    "包含不存在或不属于当前用户的购物车项");
        }
        return cartItemMapper.logicDeleteByUserAndIds(userId, ids);
    }

    /* ---------------- M08-07 清空购物车 ---------------- */

    @Override
    public void clear() {
        cartItemMapper.logicDeleteAllByUser(SecurityUtils.currentUserId());
    }

    /* ---------------- 私有辅助 ---------------- */

    private boolean isOnSale(Goods goods) {
        return Integer.valueOf(STATUS_ON_SALE).equals(goods.getGoodsStatus())
                && Integer.valueOf(AUDIT_APPROVED).equals(goods.getAuditStatus());
    }

    private void checkStock(Goods goods, int quantity) {
        int stock = goods.getStock() == null ? 0 : goods.getStock();
        if (quantity > stock) {
            throw new BizException(CartErrorEnum.CART_QUANTITY_EXCEED_STOCK.getCode(),
                    CartErrorEnum.CART_QUANTITY_EXCEED_STOCK.getDesc());
        }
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
}
