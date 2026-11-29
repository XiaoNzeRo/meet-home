package com.jxufe.nzy.lease.web.app.service;

import com.jxufe.nzy.lease.model.enums.AppointmentReminderType;

/**
 * 预约提醒服务。
 */
public interface AppointmentReminderService {

    /**
     * 发送指定提醒类型的预约通知。
     * @param reminderType 提醒类型
     */
    void sendReminders(AppointmentReminderType reminderType);
}
