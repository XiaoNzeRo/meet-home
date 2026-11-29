package com.jxufe.nzy.lease.web.app.vo.repair;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.jxufe.nzy.lease.model.enums.RepairOrderStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.Date;

/**
 * 报修列表项返回对象。
 */
@Data
@Schema(description = "报修列表项")
public class RepairOrderItemVo {

    @Schema(description = "工单id")
    private Long id;

    @Schema(description = "故障类别id")
    private Long categoryId;

    @Schema(description = "故障类别名称")
    private String categoryName;

    @Schema(description = "工单状态")
    private RepairOrderStatus status;

    @Schema(description = "工单状态名称")
    private String statusName;

    @Schema(description = "期望上门时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date preferredVisitTime;

    @Schema(description = "预约上门时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date scheduledTime;

    @Schema(description = "公寓名称")
    private String apartmentName;

    @Schema(description = "房间号")
    private String roomNumber;

    @Schema(description = "封面图片")
    private String coverUrl;

    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;
}
