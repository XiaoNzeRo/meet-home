package com.jxufe.nzy.lease.model.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Date;

/**
 * 租约到期提醒记录表。
 * 用于记录某租约在指定提前天数是否已发送提醒。
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName(value = "lease_expire_reminder_record")
@Schema(description = "租约到期提醒记录表")
public class LeaseExpireReminderRecord extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Schema(description = "租约ID（逻辑外键）")
    @TableField(value = "lease_agreement_id")
    private Long leaseAgreementId;

    @Schema(description = "提前提醒天数")
    @TableField(value = "days_before")
    private Integer daysBefore;

    @Schema(description = "对应通知ID（可为空）")
    @TableField(value = "notice_id")
    private Long noticeId;

    @Schema(description = "提醒触发时间")
    @TableField(value = "remind_time")
    private Date remindTime;
}
