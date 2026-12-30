package com.gdlr.model.DTO;

import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * M07-09 完成预约请求体。
 */
@Data
public class AppointmentCompleteForm {
    /** 指导结论/建议，最多 500 字 */
    @Size(max = 500, message = "指导结论最多 500 字")
    private String summary;
}
