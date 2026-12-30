package com.gdlr.model.DTO;

import lombok.Data;

/**
 * M07-05 修改预约请求体。
 */
@Data
public class AppointmentModForm {
    private String scheduleId;
    private String topic;
    private String description;
}
