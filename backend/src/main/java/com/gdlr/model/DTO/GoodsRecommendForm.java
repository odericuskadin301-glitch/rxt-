package com.gdlr.model.DTO;

import lombok.Data;

@Data
public class GoodsRecommendForm {
    private String type;
    private String categoryId;
    private Integer limit;
}
