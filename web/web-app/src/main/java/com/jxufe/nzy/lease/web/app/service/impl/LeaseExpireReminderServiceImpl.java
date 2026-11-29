package com.jxufe.nzy.lease.web.app.service.impl;

import com.jxufe.nzy.lease.model.entity.LeaseExpireReminderRecord;
import com.jxufe.nzy.lease.model.entity.UserNotice;
import com.jxufe.nzy.lease.model.enums.LeaseStatus;
import com.jxufe.nzy.lease.model.enums.UserNoticeType;
import com.jxufe.nzy.lease.web.app.mapper.LeaseAgreementMapper;
import com.jxufe.nzy.lease.web.app.mapper.LeaseExpireReminderRecordMapper;
import com.jxufe.nzy.lease.web.app.service.LeaseExpireReminderService;
import com.jxufe.nzy.lease.web.app.service.UserNoticeService;
import com.jxufe.nzy.lease.web.app.vo.agreement.LeaseExpireReminderItemVo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.sql.Date;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 租约到期提醒服务实现。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class LeaseExpireReminderServiceImpl implements LeaseExpireReminderService {

    private final LeaseAgreementMapper leaseAgreementMapper;
    private final LeaseExpireReminderRecordMapper leaseExpireReminderRecordMapper;
    private final UserNoticeService userNoticeService;
    private final PlatformTransactionManager transactionManager;

    @Override
    public void sendReminders(int daysBefore) {
        if (daysBefore <= 0) {
            return;
        }

        // 1. 计算目标到期日期（只比较日期，无时间）
        LocalDate targetDate = LocalDate.now().plusDays(daysBefore);
        Date sqlDate = Date.valueOf(targetDate);

        // 2. 过滤有效租约状态
        List<Integer> statusCodes = Arrays.asList(
                LeaseStatus.SIGNED,
                LeaseStatus.WITHDRAWING,
                LeaseStatus.RENEWING,
                LeaseStatus.WAITING_PAYMENT
        ).stream().map(LeaseStatus::getCode).collect(Collectors.toList());

        // 3. 查询候选数据（排除已发送记录）
        List<LeaseExpireReminderItemVo> candidates = leaseAgreementMapper.listExpireReminderCandidates(
                sqlDate,
                statusCodes,
                daysBefore
        );

        if (candidates.isEmpty()) {
            return;
        }

        // 4. 单条事务处理，避免单条失败影响全部
        TransactionTemplate transactionTemplate = new TransactionTemplate(transactionManager);
        for (LeaseExpireReminderItemVo item : candidates) {
            transactionTemplate.execute(status -> {
                try {
                    sendSingleReminder(item, daysBefore);
                } catch (Exception e) {
                    status.setRollbackOnly();
                    log.error("租约到期提醒发送失败，leaseAgreementId={}, daysBefore={}",
                            item.getLeaseAgreementId(), daysBefore, e);
                }
                return null;
            });
        }
    }

    /**
     * 发送单条租约到期提醒并记录发送情况。
     * @param item 候选数据
     * @param daysBefore 提前天数
     */
    private void sendSingleReminder(LeaseExpireReminderItemVo item, int daysBefore) {
        // 1. 先写入提醒记录，利用唯一索引防止重复发送
        LeaseExpireReminderRecord record = new LeaseExpireReminderRecord();
        record.setLeaseAgreementId(item.getLeaseAgreementId());
        record.setDaysBefore(daysBefore);
        record.setRemindTime(new java.util.Date());

        try {
            leaseExpireReminderRecordMapper.insert(record);
        } catch (DuplicateKeyException duplicateKeyException) {
            return;
        }

        // 2. 构造系统通知
        Long noticeUserId = parseUserId(item.getUserId());
        if (noticeUserId == null) {
            return;
        }

        UserNotice notice = new UserNotice();
        notice.setUserId(noticeUserId);
        notice.setType(UserNoticeType.SYSTEM);
        notice.setTitle("租约到期提醒");
        notice.setContent(buildContent(item, daysBefore));
        notice.setTargetId(item.getLeaseAgreementId());
        notice.setIsRead(false);
        userNoticeService.saveNotice(notice);

        // 3. 回写通知ID
        record.setNoticeId(notice.getId());
        leaseExpireReminderRecordMapper.updateById(record);
    }

    /**
     * 生成通知文本内容。
     * @param item 候选数据
     * @param daysBefore 提前天数
     * @return 通知内容
     */
    private String buildContent(LeaseExpireReminderItemVo item, int daysBefore) {
        String dateText = formatDate(item.getLeaseEndDate());
        String roomText = defaultIfBlank(item.getRoomNumber(), "房间");
        String apartmentText = defaultIfBlank(item.getApartmentName(), "公寓");
        return String.format("您的租约将在%d天后到期（到期日：%s，房源：%s %s）。请提前安排续约或退租。",
                daysBefore, dateText, apartmentText, roomText);
    }

    /**
     * 格式化日期。
     * @param date 日期
     * @return yyyy-MM-dd 字符串
     */
    private String formatDate(java.util.Date date) {
        if (date == null) {
            return "-";
        }
        SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd");
        return formatter.format(date);
    }

    /**
     * 解析用户ID字符串为 Long。
     * @param userId 用户ID字符串
     * @return Long 用户ID（解析失败返回 null）
     */
    private Long parseUserId(String userId) {
        if (userId == null || userId.trim().isEmpty()) {
            return null;
        }
        try {
            return Long.parseLong(userId);
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    /**
     * 空字符串兜底处理。
     * @param value 原始文本
     * @param defaultValue 默认文本
     * @return 处理后的文本
     */
    private String defaultIfBlank(String value, String defaultValue) {
        if (value == null || value.trim().isEmpty()) {
            return defaultValue;
        }
        return value;
    }
}
