package com.jxufe.nzy.lease.web.admin.vo.repair;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.jxufe.nzy.lease.model.enums.RepairOrderStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 报修工单详情返回对象（包含图片列表）。
 */
@Data
@Schema(description = "报修工单详情")
public class RepairOrderDetailVo {

    @Schema(description = "工单 id")
    private Long id;

    @Schema(description = "用户 id")
    private Long userId;

    @Schema(description = "租约 id")
    private Long leaseAgreementId;

    @Schema(description = "公寓 id")
    private Long apartmentId;

    @Schema(description = "公寓名称")
    private String apartmentName;

    @Schema(description = "房间 id")
    private Long roomId;

    @Schema(description = "房间号")
    private String roomNumber;

    @Schema(description = "联系人姓名")
    private String contactName;

    @Schema(description = "联系人电话")
    private String contactPhone;

    @Schema(description = "故障类别 id")
    private Long categoryId;

    @Schema(description = "故障类别名称")
    private String categoryName;

    @Schema(description = "问题描述")
    private String description;

    @Schema(description = "期望上门时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date preferredVisitTime;

    @Schema(description = "预约上门时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date scheduledTime;

    @Schema(description = "工单状态")
    private RepairOrderStatus status;

    @Schema(description = "工单状态名称")
    private String statusName;

    @Schema(description = "审核备注/驳回原因")
    private String auditRemark;

    @Schema(description = "维修人员姓名")
    private String maintainerName;

    @Schema(description = "维修人员电话")
    private String maintainerPhone;

    @Schema(description = "维修完成时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date finishTime;

    @Schema(description = "租客验收时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date acceptTime;

    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    @Schema(description = "图片地址列表")
    private List<String> imageUrls = new ArrayList<>();
}
