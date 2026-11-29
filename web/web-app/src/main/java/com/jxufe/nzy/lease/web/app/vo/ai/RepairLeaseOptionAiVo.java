package com.jxufe.nzy.lease.web.app.vo.ai;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.Date;

/**
 * AI 代报修场景下的有效租约选项（精简识别字段）。
 */
@Data
@Schema(description = "AI 代报修有效租约选项")
public class RepairLeaseOptionAiVo {

    @Schema(description = "租约id")
    private Long leaseAgreementId;

    @Schema(description = "公寓名称")
    private String apartmentName;

    @Schema(description = "房间号")
    private String roomNumber;

    @Schema(description = "租约开始日期")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date leaseStartDate;

    @Schema(description = "租约结束日期")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date leaseEndDate;

    @Schema(description = "租约状态名称")
    private String leaseStatusName;
}
