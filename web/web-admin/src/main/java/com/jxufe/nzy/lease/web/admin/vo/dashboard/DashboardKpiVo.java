package com.jxufe.nzy.lease.web.admin.vo.dashboard;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 首页核心 KPI。
 */
@Data
@Schema(description = "首页核心KPI")
public class DashboardKpiVo {

    @Schema(description = "用户总数")
    private Long userTotal;

    @Schema(description = "公寓总数")
    private Long apartmentTotal;

    @Schema(description = "已发布公寓数")
    private Long apartmentReleasedTotal;

    @Schema(description = "房间总数")
    private Long roomTotal;

    @Schema(description = "在租房间数")
    private Long occupiedRoomTotal;

    @Schema(description = "入住率（百分比）")
    private BigDecimal occupancyRate;

    @Schema(description = "生效租约数")
    private Long leaseActiveTotal;

    @Schema(description = "待支付账单数")
    private Long pendingBillCount;

    @Schema(description = "待支付账单金额")
    private BigDecimal pendingBillAmount;

    @Schema(description = "本月已支付订单数")
    private Long paidOrderMonthCount;

    @Schema(description = "本月已收金额")
    private BigDecimal paidAmountMonth;

    @Schema(description = "待处理报修数")
    private Long repairPendingCount;

    @Schema(description = "待处理举报数")
    private Long reportPendingCount;

    @Schema(description = "待看房预约数")
    private Long appointmentWaitingCount;

    @Schema(description = "帖子总数")
    private Long postTotal;

    @Schema(description = "正常帖子数")
    private Long postNormalTotal;

    @Schema(description = "封禁帖子数")
    private Long postBannedTotal;
}
