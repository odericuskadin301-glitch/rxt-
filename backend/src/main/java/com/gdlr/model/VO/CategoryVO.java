package com.gdlr.model.VO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 商品/知识分类树节点
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class CategoryVO {
    private String id;                 //分类 ID
    private String name;               //分类名称
    private String parentId;           //父级 ID，顶级为 0
    private Integer level;             //层级，最多 3 级
    private String iconUrl;            //分类图标
    private Integer sort;              //排序值
    private Integer goodsCount;        //该分类下商品数量
    private List<CategoryVO> children; //子分类
}
