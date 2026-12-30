package com.gdlr.model.QUERY;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 分页与排序公共参数，所有分页接口均支持
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class PageQuery {
    private Integer pageNum = 1;      //页码，默认 1，最小 1
    private Integer pageSize = 10;    //每页条数，默认 10，最大 100
    private String orderBy;           //排序字段，仅允许各接口列出的字段，默认按创建时间倒序
    private String orderDir = "desc"; //排序方向：asc / desc，默认 desc
}
