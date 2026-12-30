package com.gdlr.model.QUERY;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * 专家预约查询条件
 */
@Data
@EqualsAndHashCode(callSuper = true)
@AllArgsConstructor
@NoArgsConstructor
public class AppointmentQuery extends PageQuery {
    private Integer appointmentStatus; //预约状态，见 AppointmentStatusEnum
    private String expertId;           //专家 ID
    private String userId;             //预约人 ID
    private String startTime;          //预约时间区间起点
    private String endTime;            //预约时间区间终点
}
