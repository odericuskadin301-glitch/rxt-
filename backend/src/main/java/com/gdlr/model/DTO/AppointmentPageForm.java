package com.gdlr.model.DTO;

import lombok.Data;

/**
 * M07-03 / M07-07 预约分页参数。
 */
@Data
public class AppointmentPageForm {
    private Integer appointmentStatus;
    private Integer pageNum;
    private Integer pageSize;
}
