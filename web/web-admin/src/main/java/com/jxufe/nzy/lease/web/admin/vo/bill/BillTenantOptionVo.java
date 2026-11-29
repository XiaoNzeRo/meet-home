package com.jxufe.nzy.lease.web.admin.vo.bill;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 房间下可选租客（租约）选项（管理端）。
 */
@Data
@Schema(description = "房间下可选租客（租约）选项")
public class BillTenantOptionVo {

    @Schema(description = "租约ID")
    private Long leaseAgreementId;

    @Schema(description = "租客ID")
    private String userId;

    @Schema(description = "租客姓名")
    private String tenantName;

    @Schema(description = "租客手机号")
    private String tenantPhone;

    @Schema(description = "租约状态编码")
    private Integer status;

    @Schema(description = "租约状态名称")
    private String statusName;
}
