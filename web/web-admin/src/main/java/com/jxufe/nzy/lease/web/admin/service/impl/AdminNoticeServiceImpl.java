package com.jxufe.nzy.lease.web.admin.service.impl;

import com.jxufe.nzy.lease.model.entity.UserNotice;
import com.jxufe.nzy.lease.model.enums.UserNoticeType;
import com.jxufe.nzy.lease.web.admin.mapper.UserNoticeMapper;
import com.jxufe.nzy.lease.web.admin.service.AdminNoticeService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 管理端系统通知服务实现。
 */
@Service
@RequiredArgsConstructor
public class AdminNoticeServiceImpl implements AdminNoticeService {

    private final UserNoticeMapper userNoticeMapper;

    @Override
    public void sendSystemNotice(Long userId, String title, String content, Long targetId) {
        UserNotice notice = new UserNotice();
        notice.setUserId(userId);
        notice.setType(UserNoticeType.SYSTEM);
        notice.setTitle(title);
        notice.setContent(content);
        notice.setTargetId(targetId);
        notice.setIsRead(false);
        userNoticeMapper.insert(notice);
    }
}
