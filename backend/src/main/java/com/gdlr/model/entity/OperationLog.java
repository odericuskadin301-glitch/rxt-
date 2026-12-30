package com.gdlr.model.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 操作日志表
 * <p>
 * 对应数据库表：t_operation_log
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class OperationLog {

    private Long id;                   // 主键
    private Long userId;               // 操作人 ID
    private String userName;           // 操作人
    private String role;               // 角色
    private String operation;          // 操作类型：LOGIN/AUDIT/DELETE/REVIEW
    private String method;             // 请求方法
    private String path;               // 接口路径
    private String ip;                 // 来源 IP
    private String params;             // 请求参数：敏感字段脱敏后存储
    private Integer costMs;            // 耗时：毫秒
    private String result;             // 结果：SUCCESS/FAIL
    private String errorMsg;           // 失败原因
    private LocalDateTime createTime;  // 操作时间
}
