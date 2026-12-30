package com.gdlr.model.VO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 专家可预约时段
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ScheduleVO {
    private String id;        //时段 ID
    private String expertId;  //专家 ID
    private String date;      //日期，yyyy-MM-dd
    private String startTime; //起始时间，HH:mm
    private String endTime;   //结束时间，HH:mm
    private Integer capacity; //可预约人数，默认 1
    private Integer booked;   //已预约人数
    private Integer status;   //状态：1 可预约、0 已停用
}
