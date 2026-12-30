package com.gdlr.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.gdlr.Util.IdGenerator;
import com.gdlr.common.api.PageResult;
import com.gdlr.common.exception.BizException;
import com.gdlr.mapper.NotificationMapper;
import com.gdlr.model.DTO.NotificationPageForm;
import com.gdlr.model.ENUMS.NotifyTypeEnum;
import com.gdlr.model.ENUMS.ResultCodeEnum;
import com.gdlr.model.VO.NotificationVO;
import com.gdlr.model.entity.Notification;
import com.gdlr.security.SecurityUtils;
import com.gdlr.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * M13-08 ~ M13-11 站内通知实现。
 */
@Service
@RequiredArgsConstructor
public class NotificationServiceImpl implements NotificationService {

    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final int DEFAULT_PAGE_SIZE = 10;
    private static final int MAX_PAGE_SIZE = 100;
    private static final long SYSTEM_USER = 0L;

    private final NotificationMapper notificationMapper;
    private final IdGenerator idGenerator;

    /* ---------------- M13-08 通知列表 ---------------- */

    @Override
    public PageResult<NotificationVO> page(NotificationPageForm form) {
        Long userId = SecurityUtils.currentUserId();
        NotificationPageForm query = form == null ? new NotificationPageForm() : form;
        int pageNum = query.getPageNum() == null || query.getPageNum() < 1 ? 1 : query.getPageNum();
        int pageSize = query.getPageSize() == null || query.getPageSize() < 1
                ? DEFAULT_PAGE_SIZE
                : Math.min(query.getPageSize(), MAX_PAGE_SIZE);
        String notifyType = normalizeType(query.getNotifyType());
        Integer isRead = query.getIsRead() == null ? null : (query.getIsRead() ? 1 : 0);

        PageHelper.startPage(pageNum, pageSize);
        List<Notification> list = notificationMapper.page(userId, notifyType, isRead);
        PageInfo<Notification> pageInfo = new PageInfo<>(list);
        List<NotificationVO> voList = pageInfo.getList().stream().map(this::toVO).toList();

        return new PageResult<>(pageInfo.getTotal(), pageInfo.getPageNum(), pageInfo.getPageSize(),
                pageInfo.getPages(), voList);
    }

    /* ---------------- M13-09 标记通知已读 ---------------- */

    @Override
    public void markRead(String id) {
        Long userId = SecurityUtils.currentUserId();
        Long notificationId = parseId(id);
        Notification notification = notificationMapper.findById(notificationId);
        if (notification == null) {
            throw new BizException(ResultCodeEnum.NOT_FOUND, "通知不存在");
        }
        if (!userId.equals(notification.getUserId())) {
            throw new BizException(ResultCodeEnum.FORBIDDEN_DATA);
        }
        // 已读的不再更新，保证幂等
        if (!Integer.valueOf(1).equals(notification.getIsRead())) {
            notificationMapper.markRead(notificationId, userId);
        }
    }

    /* ---------------- M13-10 全部标记已读 ---------------- */

    @Override
    public Integer markAllRead() {
        return notificationMapper.markAllRead(SecurityUtils.currentUserId());
    }

    /* ---------------- M13-11 未读通知数量 ---------------- */

    @Override
    public Integer unreadCount() {
        return notificationMapper.countUnread(SecurityUtils.currentUserId());
    }

    /* ---------------- 供业务模块写入通知 ---------------- */

    @Override
    public void send(Long userId, NotifyTypeEnum type, String title, String content, Long bizId) {
        if (userId == null || type == null || !StringUtils.hasText(title)) {
            throw new BizException(ResultCodeEnum.PARAM_INVALID, "通知接收人、类型与标题不能为空");
        }
        Notification notification = new Notification();
        notification.setId(idGenerator.nextId());
        notification.setUserId(userId);
        notification.setNotifyType(type.getCode());
        notification.setTitle(title);
        notification.setContent(content);
        notification.setBizId(bizId);
        notification.setIsRead(0);
        notification.setCreateBy(SYSTEM_USER);
        notificationMapper.insert(notification);
    }

    /* ---------------- 私有辅助 ---------------- */

    private NotificationVO toVO(Notification notification) {
        NotificationVO vo = new NotificationVO();
        vo.setId(String.valueOf(notification.getId()));
        vo.setNotifyType(notification.getNotifyType());
        vo.setTitle(notification.getTitle());
        vo.setContent(notification.getContent());
        vo.setBizId(notification.getBizId() == null ? null : String.valueOf(notification.getBizId()));
        vo.setIsRead(Integer.valueOf(1).equals(notification.getIsRead()));
        vo.setCreatedAt(notification.getCreateTime() == null ? null
                : notification.getCreateTime().format(DATE_TIME));
        return vo;
    }

    /** 允许传枚举名（ORDER）或枚举编码（order），统一转成编码查询。 */
    private String normalizeType(String raw) {
        if (!StringUtils.hasText(raw)) {
            return null;
        }
        String type = raw.trim();
        for (NotifyTypeEnum item : NotifyTypeEnum.values()) {
            if (item.name().equalsIgnoreCase(type) || item.getCode().equalsIgnoreCase(type)) {
                return item.getCode();
            }
        }
        throw new BizException(ResultCodeEnum.PARAM_INVALID, "通知类型不合法");
    }

    private Long parseId(String id) {
        try {
            return Long.valueOf(id);
        } catch (NumberFormatException e) {
            throw new BizException(ResultCodeEnum.PARAM_INVALID, "通知 ID 不合法");
        }
    }
}
