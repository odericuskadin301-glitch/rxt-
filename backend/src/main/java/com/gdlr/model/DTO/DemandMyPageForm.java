package com.gdlr.model.DTO;

import lombok.Data;

/**
 * M03-05 我的需求分页参数。
 */
@Data
public class DemandMyPageForm {
    private Integer demandStatus;
    private Integer pageNum;
    private Integer pageSize;
}
