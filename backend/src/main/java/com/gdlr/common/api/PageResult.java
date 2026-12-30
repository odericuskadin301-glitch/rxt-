package com.gdlr.common.api;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 所有分页接口的统一返回结构，T 为列表元素类型
 * @param <T>
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class PageResult<T> {
    private Long total;       //满足条件的总记录数
    private Integer pageNum;  //当前页码
    private Integer pageSize; //每页条数
    private Integer pages;    //总页数
    private List<T> list;
}
