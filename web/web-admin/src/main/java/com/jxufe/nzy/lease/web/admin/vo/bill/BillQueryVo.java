package com.jxufe.nzy.lease.web.admin.vo.bill;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 账单查询条件（管理端）。
 */
@Data
@Schema(description = "账单查询条件")
public class BillQueryVo {

    @Schema(description = "订单号（模糊匹配）")
    private String orderNo;

    @Schema(description = "租客手机号（模糊匹配）")
    private String userPhone;

    @Schema(description = "租客昵称（模糊匹配）")
    private String userNickname;

    @Schema(description = "业务类型")
    private Integer bizType;

    @Schema(description = "订单状态")
    private Integer status;

    @Schema(description = "支付渠道")
    private Integer payChannel;

    @Schema(description = "租约ID")
    private Long leaseAgreementId;

    @Schema(description = "公寓ID")
    private Long apartmentId;

    @Schema(description = "房间号（模糊匹配）")
    private String roomNumber;

    @Schema(description = "开始时间（yyyy-MM-dd HH:mm:ss）")
    private String startTime;

    @Schema(description = "结束时间（yyyy-MM-dd HH:mm:ss）")
    private String endTime;
}
