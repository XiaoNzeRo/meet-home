package com.jxufe.nzy.lease.web.app.schedule;

import com.jxufe.nzy.lease.web.app.service.LeaseExpireReminderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 租约到期提醒调度任务。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class LeaseExpireReminderSchedule {

    private final LeaseExpireReminderService leaseExpireReminderService;

    /**
     * 每天 09:00 执行一次到期提醒（提前7天、1天）。
     */
    @Scheduled(cron = "0 0 9 * * *")
    public void sendExpireReminders() {
        try {
            leaseExpireReminderService.sendReminders(7);
            leaseExpireReminderService.sendReminders(1);
        } catch (Exception e) {
            log.error("租约到期提醒任务执行失败: {}", e.getMessage(), e);
        }
    }
}
