package com.gdlr.model.DTO;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * M07-02 发起预约请求体。
 */
@Data
public class AppointmentCreateForm {
    @NotBlank(message = "专家 ID 不能为空")
    private String expertId;

    @NotBlank(message = "时段 ID 不能为空")
    private String scheduleId;

    @NotBlank(message = "联系电话不能为空")
    private String phone;

    @NotBlank(message = "指导主题不能为空")
    @Size(min = 5, max = 50, message = "指导主题长度需为 5-50 字")
    private String topic;

    @Size(max = 500, message = "问题描述最多 500 字")
    private String description;
}
