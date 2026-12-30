package com.gdlr.model.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 分类属性模板表
 * <p>
 * 对应数据库表：t_category_attribute
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CategoryAttribute {

    private Long id;                   // 主键
    private Long categoryId;           // 分类 ID
    private String fieldKey;           // 属性编码：英文小驼峰
    private String fieldName;          // 属性名称
    private String fieldType;          // 控件类型：TEXT/NUMBER/SELECT/DATE
    private String options;            // 可选值：JSON 数组，SELECT 时使用
    private Integer required;          // 是否必填
    private Integer sort;              // 排序值
    private Long createBy;             // 创建人：关联 t_user.id，系统任务为 0
    private LocalDateTime createTime;  // 创建时间
    private Long updateBy;             // 更新人
    private LocalDateTime updateTime;  // 更新时间：更新时自动刷新
    private Integer deleted;           // 逻辑删除：0 正常、1 已删除
}
