package com.gdlr.model.DTO;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * M07-08 专家处理预约请求体。
 */
@Data
public class AppointmentHandleForm {
    /** 20 接受、30 拒绝 */
    @NotNull(message = "处理状态不能为空")
    private Integer appointmentStatus;
    /** 处理意见，拒绝时必填 */
    private String handleRemark;
}
