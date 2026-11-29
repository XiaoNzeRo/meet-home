package com.jxufe.nzy.lease.web.admin.schedule;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.jxufe.nzy.lease.model.entity.LeaseAgreement;
import com.jxufe.nzy.lease.model.entity.ViewAppointment;
import com.jxufe.nzy.lease.model.enums.AppointmentStatus;
import com.jxufe.nzy.lease.model.enums.LeaseStatus;
import com.jxufe.nzy.lease.web.admin.service.VectorRoomIndexService;
import com.jxufe.nzy.lease.web.admin.service.LeaseAgreementService;
import com.jxufe.nzy.lease.web.admin.service.ViewAppointmentService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.Date;

@Slf4j
@Component
public class ScheduleTasks {

    private LeaseAgreementService leaseAgreementService;

    private ViewAppointmentService viewAppointmentService;

    private VectorRoomIndexService vectorRoomIndexService;

    @Autowired
    public void setLeaseAgreementService(LeaseAgreementService leaseAgreementService) {
        this.leaseAgreementService = leaseAgreementService;
    }

    @Autowired
    public void setViewAppointmentService(ViewAppointmentService viewAppointmentService) {
        this.viewAppointmentService = viewAppointmentService;
    }

    @Autowired
    public void setVectorRoomIndexService(VectorRoomIndexService vectorRoomIndexService) {
        this.vectorRoomIndexService = vectorRoomIndexService;
    }

    /**
     * 每天 0：0：0 检查并更新租约状态 （检查租约是否到期）
     */
    @Scheduled(cron = "0 0 0 * * * ")
    public void checkLeaseStatus() {
        LambdaUpdateWrapper<LeaseAgreement> wrapper = new LambdaUpdateWrapper<>();
        wrapper.lt(LeaseAgreement::getLeaseEndDate, new Date());    // 当前日期大于租约到期时间
        wrapper.in(LeaseAgreement::getStatus,
                LeaseStatus.SIGNED,
                LeaseStatus.WITHDRAWING,
                LeaseStatus.RENEWING,
                LeaseStatus.WAITING_PAYMENT);
        wrapper.set(LeaseAgreement::getStatus, LeaseStatus.EXPIRED);

        leaseAgreementService.update(wrapper);
    }

    /**
     * 每天 0：0：0 检查并更新租约状态，将非法租约状态设置为 ILLEGAL
     */
    @Scheduled(cron = "0 0 0 * * * ")
    public void checkLeaseLegal() {
        log.info("非法合约数：{} 条", leaseAgreementService.checkLeaseLegal());
    }

    /**
     * 每天 0：0：0 检查并更新预约状态，将已经逾期一星期的预约的状态改为 EXPIRED（已逾期）
     */
    @Scheduled(cron = "0 0 0 * * * ")
    public void checkViewAppointmentExpired() {
        // 计算一个星期之前的日期
        Date oneWeekAgo = new Date(System.currentTimeMillis() - 7L * 24 * 60 * 60 * 1000);

        // 更新预约状态：将预约时间在一周前且状态仍为 WAITING 的预约改为 EXPIRED
        LambdaUpdateWrapper<ViewAppointment> wrapper = new LambdaUpdateWrapper<>();
        wrapper.le(ViewAppointment::getAppointmentTime, oneWeekAgo)  // 预约时间小于等于一周前
                .eq(ViewAppointment::getAppointmentStatus, AppointmentStatus.WAITING)   // 状态仍为待看房
                .set(ViewAppointment::getAppointmentStatus, AppointmentStatus.EXPIRED); // 设置为已过期

        viewAppointmentService.update(wrapper);
    }

    /**
     * 每天 0：0：0 重建向量数据库
     */
    @Scheduled(cron = "0 0 0 * * * ")
    public void rebuildVectorDB() {
        try {
            // 重建房间信息（不清空全量向量，避免影响文档向量）
            vectorRoomIndexService.rebuildAllRoomIndex();
            log.info("向量数据库重建完成（房间向量已重建）");
        } catch (Exception e) {
            log.info("向量数据库重建失败: {}", e.getMessage());
        }
    }

}
