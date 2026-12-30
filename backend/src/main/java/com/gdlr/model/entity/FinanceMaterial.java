package com.gdlr.model.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 融资材料表
 * <p>
 * 对应数据库表：t_finance_material
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class FinanceMaterial {

    private Long id;                   // 主键
    private Long financeId;            // 融资 ID
    private String materialType;       // 材料类型：ID_CARD/LAND_CONTRACT/INCOME_PROOF/BANK_FLOW/OTHER
    private Long fileId;               // 文件 ID：关联 t_file.id
    private String fileName;           // 文件名
    private String url;                // 访问地址
    private Long createBy;             // 创建人：关联 t_user.id，系统任务为 0
    private LocalDateTime createTime;  // 创建时间
    private Long updateBy;             // 更新人
    private LocalDateTime updateTime;  // 更新时间：更新时自动刷新
    private Integer deleted;           // 逻辑删除：0 正常、1 已删除
}
