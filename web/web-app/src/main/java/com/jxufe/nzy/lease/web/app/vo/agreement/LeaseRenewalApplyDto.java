package com.jxufe.nzy.lease.web.app.vo.agreement;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

@Data
@Schema(description = "续约申请参数")
public class LeaseRenewalApplyDto {

    @Schema(description = "租约id")
    private Long agreementId;

    @Schema(description = "申请租期id")
    private Long leaseTermId;

    @Schema(description = "支付方式id（续约不可修改，需与当前租约一致）")
    private Long paymentTypeId;

    @Schema(description = "申请租金（元/月）")
    private BigDecimal rent;

    @Schema(description = "申请租约开始日期")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date leaseStartDate;

    @Schema(description = "申请租约结束日期")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date leaseEndDate;
}
