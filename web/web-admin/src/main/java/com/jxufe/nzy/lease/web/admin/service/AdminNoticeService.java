package com.jxufe.nzy.lease.web.admin.service;

/**
 * 管理端系统通知服务。
 */
public interface AdminNoticeService {

    /**
     * 发送系统通知给指定用户。
     * @param userId 接收用户ID
     * @param title 通知标题
     * @param content 通知内容
     * @param targetId 业务目标ID（如预约ID/租约ID/订单ID）
     */
    void sendSystemNotice(Long userId, String title, String content, Long targetId);
}
