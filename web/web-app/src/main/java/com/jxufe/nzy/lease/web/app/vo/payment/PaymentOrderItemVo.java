package com.jxufe.nzy.lease.web.app.vo.payment;

import com.jxufe.nzy.lease.model.enums.PayBizType;
import com.jxufe.nzy.lease.model.enums.PayChannel;
import com.jxufe.nzy.lease.model.enums.PayOrderStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Schema(description = "支付订单列表项VO")
public class PaymentOrderItemVo {

    @Schema(description = "订单ID")
    private Long id;

    @Schema(description = "订单号")
    private String orderNo;

    @Schema(description = "用户ID")
    private String userId;

    @Schema(description = "租约ID")
    private Long leaseAgreementId;

    @Schema(description = "房间ID")
    private Long roomId;

    @Schema(description = "公寓ID")
    private Long apartmentId;

    @Schema(description = "业务类型")
    private PayBizType bizType;

    @Schema(description = "支付金额")
    private BigDecimal amount;

    @Schema(description = "订单状态")
    private PayOrderStatus status;

    @Schema(description = "支付渠道")
    private PayChannel payChannel;

    @Schema(description = "支付时间")
    private LocalDateTime payTime;

    @Schema(description = "模拟交易流水号")
    private String mockTradeNo;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    // 关联信息
    @Schema(description = "公寓名称")
    private String apartmentName;

    @Schema(description = "房间号")
    private String roomNumber;

    @Schema(description = "房间图片URL")
    private String roomGraphUrl;
}
