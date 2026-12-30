package com.gdlr.model.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 字典表
 * <p>
 * 对应数据库表：t_dict
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Dict {

    private Long id;                   // 主键
    private String dictType;           // 字典类型：如 EXPERT_FIELD
    private String dictCode;           // 字典编码
    private String dictName;           // 显示名称
    private Integer sort;              // 排序值
    private String extra;              // 扩展信息
    private Integer status;            // 状态
    private Long createBy;             // 创建人：关联 t_user.id，系统任务为 0
    private LocalDateTime createTime;  // 创建时间
    private Long updateBy;             // 更新人
    private LocalDateTime updateTime;  // 更新时间：更新时自动刷新
    private Integer deleted;           // 逻辑删除：0 正常、1 已删除
}
