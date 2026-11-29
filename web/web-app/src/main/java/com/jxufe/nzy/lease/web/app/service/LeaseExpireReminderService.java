package com.jxufe.nzy.lease.web.app.service;

/**
 * 租约到期提醒服务。
 */
public interface LeaseExpireReminderService {

    /**
     * 发送指定提前天数的租约到期提醒。
     * @param daysBefore 提前天数
     */
    void sendReminders(int daysBefore);
}
