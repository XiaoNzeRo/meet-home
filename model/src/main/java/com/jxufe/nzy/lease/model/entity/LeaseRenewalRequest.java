package com.jxufe.nzy.lease.model.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.jxufe.nzy.lease.model.enums.LeaseRenewalStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.util.Date;

@Schema(description = "续约申请表")
@TableName(value = "lease_renewal_request")
@Data
@EqualsAndHashCode(callSuper = true)
public class LeaseRenewalRequest extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Schema(description = "关联租约id")
    @TableField(value = "lease_agreement_id")
    private Long leaseAgreementId;

    @Schema(description = "申请的租期id")
    @TableField(value = "requested_lease_term_id")
    private Long requestedLeaseTermId;

    @Schema(description = "申请的支付方式id")
    @TableField(value = "requested_payment_type_id")
    private Long requestedPaymentTypeId;

    @Schema(description = "申请租金（元/月）")
    @TableField(value = "requested_rent")
    private BigDecimal requestedRent;

    @Schema(description = "申请租约开始日期")
    @JsonFormat(pattern = "yyyy-MM-dd")
    @TableField(value = "requested_lease_start_date")
    private Date requestedLeaseStartDate;

    @Schema(description = "申请租约结束日期")
    @JsonFormat(pattern = "yyyy-MM-dd")
    @TableField(value = "requested_lease_end_date")
    private Date requestedLeaseEndDate;

    @Schema(description = "申请状态")
    @TableField(value = "status")
    private LeaseRenewalStatus status;

}
