package com.gdlr.model.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 轮播图表
 * <p>
 * 对应数据库表：t_banner
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Banner {

    private Long id;                   // 主键
    private String title;              // 标题
    private String imageUrl;           // 图片地址
    private String linkUrl;            // 跳转地址
    private Integer sort;              // 排序值
    private Integer status;            // 状态
    private Long createBy;             // 创建人：关联 t_user.id，系统任务为 0
    private LocalDateTime createTime;  // 创建时间
    private Long updateBy;             // 更新人
    private LocalDateTime updateTime;  // 更新时间：更新时自动刷新
    private Integer deleted;           // 逻辑删除：0 正常、1 已删除
}
