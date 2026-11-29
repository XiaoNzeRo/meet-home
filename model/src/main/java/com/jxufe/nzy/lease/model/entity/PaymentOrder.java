package com.jxufe.nzy.lease.model.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.jxufe.nzy.lease.model.enums.PayBizType;
import com.jxufe.nzy.lease.model.enums.PayChannel;
import com.jxufe.nzy.lease.model.enums.PayOrderStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Schema(description = "支付订单表")
@TableName(value = "payment_order")
@Data
@EqualsAndHashCode(callSuper = true)
public class PaymentOrder extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Schema(description = "订单号")
    @TableField(value = "order_no")
    private String orderNo;

    @Schema(description = "用户ID")
    @TableField(value = "user_id")
    private String userId;

    @Schema(description = "租约ID")
    @TableField(value = "lease_agreement_id")
    private Long leaseAgreementId;

    @Schema(description = "房间ID")
    @TableField(value = "room_id")
    private Long roomId;

    @Schema(description = "公寓ID")
    @TableField(value = "apartment_id")
    private Long apartmentId;

    @Schema(description = "业务类型")
    @TableField(value = "biz_type")
    private PayBizType bizType;

    @Schema(description = "支付金额")
    @TableField(value = "amount")
    private BigDecimal amount;

    @Schema(description = "订单状态")
    @TableField(value = "status")
    private PayOrderStatus status;

    @Schema(description = "支付渠道")
    @TableField(value = "pay_channel")
    private PayChannel payChannel;

    @Schema(description = "支付时间")
    @TableField(value = "pay_time")
    private LocalDateTime payTime;

    @Schema(description = "模拟交易流水号")
    @TableField(value = "mock_trade_no")
    private String mockTradeNo;

    @Schema(description = "备注")
    @TableField(value = "remark")
    private String remark;

    @Schema(description = "租金覆盖开始日期（含）")
    @TableField(value = "period_start_date")
    private LocalDate periodStartDate;

    @Schema(description = "租金覆盖结束日期（不含）")
    @TableField(value = "period_end_date")
    private LocalDate periodEndDate;
}
