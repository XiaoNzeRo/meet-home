package com.jxufe.nzy.lease.web.app.vo.appointment;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.Date;

/**
 * 预约提醒候选数据 VO。
 * 用于提醒任务一次性加载所需的预约与房间/公寓信息。
 */
@Data
@Schema(description = "预约提醒候选数据")
public class AppointmentReminderItemVo {

    @Schema(description = "预约ID")
    private Long appointmentId;

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "预约时间")
    private Date appointmentTime;

    @Schema(description = "公寓名称")
    private String apartmentName;

    @Schema(description = "房间号")
    private String roomNumber;
}
