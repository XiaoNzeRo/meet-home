package com.jxufe.nzy.lease.web.admin.vo.bill;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 账单详情（管理端）。
 */
@Data
@Schema(description = "账单详情")
public class BillDetailVo {

    @Schema(description = "账单ID")
    private Long id;

    @Schema(description = "订单号")
    private String orderNo;

    @Schema(description = "租客ID")
    private String userId;

    @Schema(description = "租客手机号")
    private String userPhone;

    @Schema(description = "租客昵称")
    private String userNickname;

    @Schema(description = "租约ID")
    private Long leaseAgreementId;

    @Schema(description = "公寓ID")
    private Long apartmentId;

    @Schema(description = "公寓名称")
    private String apartmentName;

    @Schema(description = "房间ID")
    private Long roomId;

    @Schema(description = "房间号")
    private String roomNumber;

    @Schema(description = "业务类型")
    private Integer bizType;

    @Schema(description = "账单金额")
    private BigDecimal amount;

    @Schema(description = "订单状态")
    private Integer status;

    @Schema(description = "支付渠道")
    private Integer payChannel;

    @Schema(description = "支付时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime payTime;

    @Schema(description = "支付流水号（模拟支付）")
    private String mockTradeNo;

    @Schema(description = "账单周期开始日期")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private LocalDate periodStartDate;

    @Schema(description = "账单周期结束日期")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private LocalDate periodEndDate;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime createTime;
}
