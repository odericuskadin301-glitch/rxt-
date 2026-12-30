package com.gdlr.service;

import com.gdlr.model.DTO.CartAddForm;
import com.gdlr.model.DTO.CartBatchDeleteForm;
import com.gdlr.model.DTO.CartUpdateForm;
import com.gdlr.model.VO.CartItemVO;
import jakarta.validation.Valid;

import java.util.List;

/**
 * M08 购物车（M08-01 ~ M08-07）。
 */
public interface CartService {
    CartItemVO add(@Valid CartAddForm form);

    List<CartItemVO> list();

    Integer count();

    CartItemVO update(String id, CartUpdateForm form);

    void delete(String id);

    Integer batchDelete(@Valid CartBatchDeleteForm form);

    void clear();
}
