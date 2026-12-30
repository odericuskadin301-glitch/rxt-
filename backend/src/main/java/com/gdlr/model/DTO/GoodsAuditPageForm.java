package com.gdlr.model.DTO;

import lombok.Data;

/**
 * M02-18 商品审核列表查询参数。
 */
@Data
public class GoodsAuditPageForm {
    /** 0 待审核、1 通过、2 驳回；不传查全部 */
    private Integer auditStatus;
    /** 商品标题关键词 */
    private String keyword;
    private Integer pageNum;
    private Integer pageSize;
}
