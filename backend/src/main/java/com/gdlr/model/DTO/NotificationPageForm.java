package com.gdlr.model.DTO;

import lombok.Data;

/**
 * M13-08 通知分页参数。
 */
@Data
public class NotificationPageForm {
    /** 通知类型，见 NotifyTypeEnum，不传为全部 */
    private String notifyType;
    /** 是否已读，不传为全部 */
    private Boolean isRead;
    private Integer pageNum;
    private Integer pageSize;
}
