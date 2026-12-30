package com.gdlr.model.DTO;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * M07-10 新增可预约时段请求体。
 */
@Data
public class ScheduleCreateForm {
    /** 日期，yyyy-MM-dd */
    @NotBlank(message = "日期不能为空")
    private String date;

    /** 开始时间，HH:mm */
    @NotBlank(message = "开始时间不能为空")
    private String startTime;

    /** 结束时间，HH:mm */
    @NotBlank(message = "结束时间不能为空")
    private String endTime;

    /** 可预约人数，默认 1 */
    @Min(value = 1, message = "可预约人数至少为 1")
    private Integer capacity;
}
