package com.gdlr.model.QUERY;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * 操作日志查询条件
 */
@Data
@EqualsAndHashCode(callSuper = true)
@AllArgsConstructor
@NoArgsConstructor
public class LogQuery extends PageQuery {
    private String keyword;   //关键字，匹配操作人、接口地址
    private String userId;    //操作人 ID
    private String operation; //操作类型，如 LOGIN、AUDIT、DELETE
    private String result;    //结果：SUCCESS / FAIL
    private String startTime; //操作时间区间起点
    private String endTime;   //操作时间区间终点
}
