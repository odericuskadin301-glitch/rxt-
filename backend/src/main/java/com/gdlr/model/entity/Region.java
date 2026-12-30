package com.gdlr.model.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 地区表
 * <p>
 * 对应数据库表：t_region
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Region {

    private Long id;         // 主键（地区编码）
    private Long parentId;   // 父级编码
    private String name;     // 地区名称
    private Integer level;   // 层级：1 省、2 市、3 区县
    private String code;     // 行政编码
    private Integer sort;    // 排序值
    private Integer status;  // 状态
}
