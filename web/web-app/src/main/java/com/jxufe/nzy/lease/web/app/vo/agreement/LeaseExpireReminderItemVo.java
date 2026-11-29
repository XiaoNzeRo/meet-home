package com.jxufe.nzy.lease.web.app.vo.agreement;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.Date;

/**
 * 租约到期提醒候选数据 VO。
 */
@Data
@Schema(description = "租约到期提醒候选数据")
public class LeaseExpireReminderItemVo {

    @Schema(description = "租约ID")
    private Long leaseAgreementId;

    @Schema(description = "用户ID")
    private String userId;

    @Schema(description = "租约结束日期")
    private Date leaseEndDate;

    @Schema(description = "公寓名称")
    private String apartmentName;

    @Schema(description = "房间号")
    private String roomNumber;
}
