package com.jxufe.nzy.lease.model.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.jxufe.nzy.lease.model.enums.AppointmentReminderType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Date;

/**
 * 预约提醒记录表。
 * 用于记录某个预约在指定提醒时机是否已发送提醒，避免重复通知。
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName(value = "appointment_reminder_record")
@Schema(description = "预约提醒记录表")
public class AppointmentReminderRecord extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Schema(description = "预约ID（逻辑外键）")
    @TableField(value = "appointment_id")
    private Long appointmentId;

    @Schema(description = "提醒类型")
    @TableField(value = "remind_type")
    private AppointmentReminderType remindType;

    @Schema(description = "对应通知ID（可为空）")
    @TableField(value = "notice_id")
    private Long noticeId;

    @Schema(description = "提醒触发时间")
    @TableField(value = "remind_time")
    private Date remindTime;
}
