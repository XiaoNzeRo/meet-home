package com.jxufe.nzy.lease.web.app.service.impl;

import com.jxufe.nzy.lease.model.entity.AppointmentReminderRecord;
import com.jxufe.nzy.lease.model.entity.UserNotice;
import com.jxufe.nzy.lease.model.enums.AppointmentReminderType;
import com.jxufe.nzy.lease.model.enums.AppointmentStatus;
import com.jxufe.nzy.lease.model.enums.UserNoticeType;
import com.jxufe.nzy.lease.web.app.mapper.AppointmentReminderRecordMapper;
import com.jxufe.nzy.lease.web.app.mapper.ViewAppointmentMapper;
import com.jxufe.nzy.lease.web.app.service.AppointmentReminderService;
import com.jxufe.nzy.lease.web.app.service.UserNoticeService;
import com.jxufe.nzy.lease.web.app.vo.appointment.AppointmentReminderItemVo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

/**
 * 预约提醒服务实现。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AppointmentReminderServiceImpl implements AppointmentReminderService {

    /**
     * 每次调度的时间窗口，避免漏发。
     */
    private static final long WINDOW_MILLIS = 60L * 1000;

    private final ViewAppointmentMapper viewAppointmentMapper;

    private final AppointmentReminderRecordMapper appointmentReminderRecordMapper;

    private final UserNoticeService userNoticeService;

    private final PlatformTransactionManager transactionManager;

    @Override
    public void sendReminders(AppointmentReminderType reminderType) {
        // 1. 计算提醒窗口，确保只取“即将到达提醒时间”的预约
        Date now = new Date();
        long offsetMillis = getOffsetMillis(reminderType);
        Date windowStart = new Date(now.getTime());
        Date windowEnd = new Date(now.getTime() + offsetMillis);

        // 2. 查询候选预约
        List<AppointmentReminderItemVo> candidates = viewAppointmentMapper.listReminderCandidates(
                windowStart,
                windowEnd,
                AppointmentStatus.WAITING.getCode(),
                reminderType.getCode()
        );

        if (candidates.isEmpty()) {
            return;
        }

        // 3. 逐条生成通知并记录提醒发送情况（单条事务，避免一条失败影响全部）
        TransactionTemplate transactionTemplate = new TransactionTemplate(transactionManager);
        for (AppointmentReminderItemVo item : candidates) {
            transactionTemplate.execute(status -> {
                try {
                    sendSingleReminder(item, reminderType, now);
                } catch (Exception e) {
                    status.setRollbackOnly();
                    log.error("预约提醒发送失败，appointmentId={}, remindType={}",
                            item.getAppointmentId(), reminderType.getCode(), e);
                }
                return null;
            });
        }
    }

    /**
     * 发送单条提醒并记录提醒发送状态。
     * @param item 预约提醒候选数据
     * @param reminderType 提醒类型
     * @param now 当前时间（减少重复创建）
     */
    private void sendSingleReminder(AppointmentReminderItemVo item,
                                    AppointmentReminderType reminderType,
                                    Date now) {
        // 1. 先写入提醒记录，利用唯一索引防止重复发送
        AppointmentReminderRecord record = new AppointmentReminderRecord();
        record.setAppointmentId(item.getAppointmentId());
        record.setRemindType(reminderType);
        record.setRemindTime(now);

        try {
            appointmentReminderRecordMapper.insert(record);
        } catch (DuplicateKeyException duplicateKeyException) {
            // 记录已存在，说明同一提醒已发送，直接跳过
            log.info("预约提醒已存在，appointmentId={}, remindType={}",
                    item.getAppointmentId(), reminderType.getCode());
            return;
        }

        // 2. 生成系统通知
        UserNotice notice = buildNotice(item, reminderType);
        userNoticeService.saveNotice(notice);

        // 3. 回写通知ID，便于后续追踪
        record.setNoticeId(notice.getId());
        appointmentReminderRecordMapper.updateById(record);
    }

    /**
     * 根据提醒类型计算时间偏移。
     * @param reminderType 提醒类型
     * @return 偏移毫秒数
     */
    private long getOffsetMillis(AppointmentReminderType reminderType) {
        if (AppointmentReminderType.BEFORE_24_HOURS.equals(reminderType)) {
            return 24L * 60 * 60 * 1000;
        }
        return 2L * 60 * 60 * 1000;
    }

    /**
     * 构造系统通知。
     * @param item 预约提醒候选数据
     * @param reminderType 提醒类型
     * @return 通知实体
     */
    private UserNotice buildNotice(AppointmentReminderItemVo item,
                                   AppointmentReminderType reminderType) {
        UserNotice notice = new UserNotice();
        notice.setUserId(item.getUserId());
        notice.setType(UserNoticeType.SYSTEM);
        notice.setTitle("看房提醒");
        notice.setContent(buildContent(item, reminderType));
        notice.setTargetId(item.getAppointmentId());
        notice.setIsRead(false);
        return notice;
    }

    /**
     * 构造通知内容，包含预约时间、位置与提醒语。
     * @param item 预约提醒候选数据
     * @param reminderType 提醒类型
     * @return 通知内容文本
     */
    private String buildContent(AppointmentReminderItemVo item,
                                AppointmentReminderType reminderType) {
        String appointmentTime = formatTime(item.getAppointmentTime());
        String timeTip = AppointmentReminderType.BEFORE_24_HOURS.equals(reminderType)
                ? "距离您的预约已经不足24小时"
                : "距离您的预约已经不足2小时";

        return String.format("%s：您预约的%s %s看房时间为%s，请提前安排出行。",
                timeTip,
                defaultIfBlank(item.getApartmentName(), "公寓"),
                defaultIfBlank(item.getRoomNumber(), "房间"),
                appointmentTime);
    }

    /**
     * 格式化时间为 yyyy-MM-dd HH:mm:ss。
     * @param date 时间
     * @return 格式化后的时间字符串
     */
    private String formatTime(Date date) {
        if (date == null) {
            return "-";
        }

        SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        return formatter.format(date);
    }

    /**
     * 空字符串兜底处理，避免内容缺失。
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
