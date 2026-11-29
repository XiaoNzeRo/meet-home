package com.jxufe.nzy.lease.web.app.dto.repair;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.Date;
import java.util.List;

/**
 * 报修申请提交参数。
 */
@Data
@Schema(description = "报修申请参数")
public class RepairApplyDto {

    @Schema(description = "租约id（逻辑外键）")
    private Long leaseAgreementId;

    @Schema(description = "故障类别id（逻辑外键）")
    private Long categoryId;

    @Schema(description = "问题描述")
    private String description;

    @Schema(description = "图片URL列表")
    private List<String> imageUrls;

    @Schema(description = "期望上门时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date preferredVisitTime;

    @Schema(description = "联系人姓名（允许用户微调）")
    private String contactName;

    @Schema(description = "联系人电话（允许用户微调）")
    private String contactPhone;
}
