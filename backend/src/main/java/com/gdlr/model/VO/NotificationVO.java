package com.gdlr.model.VO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 站内通知
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class NotificationVO {
    private String id;         //通知 ID
    private String notifyType; //通知类型，见 NotifyTypeEnum
    private String title;      //标题
    private String content;    //内容
    private String bizId;      //关联业务 ID，点击后跳转
    private Boolean isRead;    //是否已读
    private String createdAt;  //时间
}
