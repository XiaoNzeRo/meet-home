package com.jxufe.nzy.lease.model.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.jxufe.nzy.lease.model.enums.RepairOrderStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Date;

/**
 * 报修工单表。
 */
@Schema(description = "报修工单表")
@TableName(value = "repair_order")
@Data
@EqualsAndHashCode(callSuper = true)
public class RepairOrder extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Schema(description = "用户 id（逻辑外键）")
    @TableField(value = "user_id")
    private Long userId;

    @Schema(description = "租约 id（逻辑外键）")
    @TableField(value = "lease_agreement_id")
    private Long leaseAgreementId;

    @Schema(description = "公寓 id（逻辑外键）")
    @TableField(value = "apartment_id")
    private Long apartmentId;

    @Schema(description = "房间 id（逻辑外键）")
    @TableField(value = "room_id")
    private Long roomId;

    @Schema(description = "联系人姓名")
    @TableField(value = "contact_name")
    private String contactName;

    @Schema(description = "联系人电话")
    @TableField(value = "contact_phone")
    private String contactPhone;

    @Schema(description = "故障类别 id（逻辑外键）")
    @TableField(value = "category_id")
    private Long categoryId;

    @Schema(description = "问题描述")
    @TableField(value = "description")
    private String description;

    @Schema(description = "期望上门时间")
    @TableField(value = "preferred_visit_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date preferredVisitTime;

    @Schema(description = "预约上门时间")
    @TableField(value = "scheduled_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date scheduledTime;

    @Schema(description = "工单状态")
    @TableField(value = "status")
    private RepairOrderStatus status;

    @Schema(description = "审核备注/驳回原因")
    @TableField(value = "audit_remark")
    private String auditRemark;

    @Schema(description = "维修人员姓名")
    @TableField(value = "maintainer_name")
    private String maintainerName;

    @Schema(description = "维修人员电话")
    @TableField(value = "maintainer_phone")
    private String maintainerPhone;

    @Schema(description = "维修完成时间")
    @TableField(value = "finish_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date finishTime;

    @Schema(description = "租客验收时间")
    @TableField(value = "accept_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date acceptTime;
}
