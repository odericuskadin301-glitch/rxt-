package com.gdlr.model.QUERY;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * 专家问答查询条件
 */
@Data
@EqualsAndHashCode(callSuper = true)
@AllArgsConstructor
@NoArgsConstructor
public class QaQuery extends PageQuery {
    private String keyword;   //关键字，匹配标题与内容
    private String fieldCode; //问题领域编码
    private Integer qaStatus; //问答状态，见 QaStatusEnum
    private String expertId;  //回复专家 ID，专家端使用
    private String askerId;   //提问人 ID，管理端使用
    private String startTime; //提问时间区间起点
    private String endTime;   //提问时间区间终点
    private String sort;      //排序方式：latest、hot

    /** true 时排除已关闭(30)的问答，供匿名浏览接口使用 */
    private Boolean excludeClosed;
}
