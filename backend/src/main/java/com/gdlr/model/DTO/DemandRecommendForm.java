package com.gdlr.model.DTO;

import lombok.Data;

/**
 * M03-04 最新/推荐需求参数。
 */
@Data
public class DemandRecommendForm {
    /** 返回条数，默认 6，最大 20 */
    private Integer limit;
}
