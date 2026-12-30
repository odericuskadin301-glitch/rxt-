package com.gdlr.service;

import com.gdlr.common.api.PageResult;
import com.gdlr.model.DTO.NotificationPageForm;
import com.gdlr.model.ENUMS.NotifyTypeEnum;
import com.gdlr.model.VO.NotificationVO;

/**
 * M13-08 ~ M13-11 站内通知。
 * <p>另外提供 {@link #send} 供业务模块在审核结果、订单状态变更、融资审核等触发点写入通知。
 */
public interface NotificationService {

    PageResult<NotificationVO> page(NotificationPageForm form);

    void markRead(String id);

    /** 全部标记已读，返回本次更新条数。 */
    Integer markAllRead();

    Integer unreadCount();

    /**
     * 写入一条站内通知，创建人记为 0（系统触发）。
     *
     * @param userId     接收人
     * @param type       通知类型
     * @param title      标题
     * @param content    内容
     * @param bizId      关联业务 ID，前端点击后跳转
     */
    void send(Long userId, NotifyTypeEnum type, String title, String content, Long bizId);
}
