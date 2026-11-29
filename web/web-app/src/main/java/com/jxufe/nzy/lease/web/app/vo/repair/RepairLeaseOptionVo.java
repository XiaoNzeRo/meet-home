package com.jxufe.nzy.lease.web.app.vo.repair;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.jxufe.nzy.lease.model.enums.LeaseStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.Date;

/**
 * 报修可选租约信息（用于前端预填联系人、公寓、房间）。
 */
@Data
@Schema(description = "报修可选租约信息")
public class RepairLeaseOptionVo {

    @Schema(description = "租约id")
    private Long leaseAgreementId;

    @Schema(description = "公寓id")
    private Long apartmentId;

    @Schema(description = "公寓名称")
    private String apartmentName;

    @Schema(description = "房间id")
    private Long roomId;

    @Schema(description = "房间号")
    private String roomNumber;

    @Schema(description = "联系人姓名")
    private String contactName;

    @Schema(description = "联系人电话")
    private String contactPhone;

    @Schema(description = "租约开始日期")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date leaseStartDate;

    @Schema(description = "租约结束日期")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date leaseEndDate;

    @Schema(description = "租约状态")
    private LeaseStatus leaseStatus;

    @Schema(description = "租约状态名称")
    private String leaseStatusName;
}
