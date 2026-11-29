package com.jxufe.nzy.lease.web.app.schedule;

import com.jxufe.nzy.lease.web.app.service.RentBillService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 租金账单定时生成任务。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class RentBillSchedule {

    private final RentBillService rentBillService;

    /**
     * 每天 00:10 执行一次租金出账任务。
     */
    @Scheduled(cron = "0 10 0 * * *")
    public void generateRentBills() {
        try {
            rentBillService.generateRentBills();
        } catch (Exception e) {
            log.error("租金账单生成任务执行失败: {}", e.getMessage(), e);
        }
    }
}
