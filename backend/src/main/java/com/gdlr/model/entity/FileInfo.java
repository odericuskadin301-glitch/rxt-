package com.gdlr.model.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 文件表
 * <p>
 * 对应数据库表：t_file
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class FileInfo {

    private Long id;                   // 主键
    private String fileName;           // 原始文件名
    private String fileKey;            // 存储键：bizType/yyyy/MM/uuid.ext
    private String fileType;           // MIME 类型
    private Long fileSize;             // 文件大小：字节
    private String url;                // 访问地址
    private String bizType;            // 业务类型：GOODS/KNOWLEDGE/QA/FINANCE/AVATAR/OTHER
    private Long uploaderId;           // 上传人 ID
    private Long createBy;             // 创建人：关联 t_user.id，系统任务为 0
    private LocalDateTime createTime;  // 创建时间
    private Long updateBy;             // 更新人
    private LocalDateTime updateTime;  // 更新时间：更新时自动刷新
    private Integer deleted;           // 逻辑删除：0 正常、1 已删除
}
