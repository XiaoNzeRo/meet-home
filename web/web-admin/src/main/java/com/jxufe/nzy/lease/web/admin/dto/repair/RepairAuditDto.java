package com.jxufe.nzy.lease.web.admin.dto.repair;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 报修审核参数。
 */
@Data
@Schema(description = "报修审核参数")
public class RepairAuditDto {

    @Schema(description = "工单 id")
    private Long id;

    @Schema(description = "是否通过（true=通过，false=驳回）")
    private Boolean approved;

    @Schema(description = "审核备注/驳回原因")
    private String auditRemark;
}
