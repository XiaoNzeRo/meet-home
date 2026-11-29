package com.jxufe.nzy.lease.web.app.schedule;

import com.jxufe.nzy.lease.model.enums.AppointmentReminderType;
import com.jxufe.nzy.lease.web.app.service.AppointmentReminderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 预约提醒调度任务。
 * 每分钟扫描一次即将到达提醒窗口的预约。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class AppointmentReminderSchedule {

    private final AppointmentReminderService appointmentReminderService;

    /**
     * 每分钟执行一次预约提醒任务。
     */
    @Scheduled(cron = "0 * * * * *")
    public void sendAppointmentReminders() {
        try {
            // 提前24小时提醒
            appointmentReminderService.sendReminders(AppointmentReminderType.BEFORE_24_HOURS);
            // 提前2小时提醒
            appointmentReminderService.sendReminders(AppointmentReminderType.BEFORE_2_HOURS);
        } catch (Exception e) {
            log.error("预约提醒任务执行失败: {}", e.getMessage(), e);
        }
    }
}
