package com.gdlr.model.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 分类表
 * <p>
 * 对应数据库表：t_category
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Category {

    private Long id;                   // 主键
    private Long parentId;             // 父级 ID：顶级为 0
    private String name;               // 分类名称
    private String type;               // 分类类型：GOODS 商品、KNOWLEDGE 知识
    private Integer level;             // 层级：1-3
    private String iconUrl;            // 图标地址
    private Integer sort;              // 排序值：升序
    private Integer status;            // 状态：0 停用、1 启用
    private Long createBy;             // 创建人：关联 t_user.id，系统任务为 0
    private LocalDateTime createTime;  // 创建时间
    private Long updateBy;             // 更新人
    private LocalDateTime updateTime;  // 更新时间：更新时自动刷新
    private Integer deleted;           // 逻辑删除：0 正常、1 已删除
}
