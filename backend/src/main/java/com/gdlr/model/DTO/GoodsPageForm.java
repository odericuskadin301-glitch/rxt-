package com.gdlr.model.DTO;

import lombok.Data;

@Data
public class GoodsPageForm {
    private Integer pageNum;
    private Integer pageSize;
    private String categoryId;
    private String sort;
}
