package com.jxufe.nzy.lease.web.admin.dto.repair;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.Date;

/**
 * 报修预约上门参数。
 */
@Data
@Schema(description = "报修预约上门参数")
public class RepairScheduleDto {

    @Schema(description = "工单 id")
    private Long id;

    @Schema(description = "预约上门时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date scheduledTime;

    @Schema(description = "维修人员姓名")
    private String maintainerName;

    @Schema(description = "维修人员电话")
    private String maintainerPhone;
}
