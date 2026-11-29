package com.jxufe.nzy.lease.web.admin.vo.dashboard;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 首页运营看板总览。
 */
@Data
@Schema(description = "首页运营看板总览")
public class DashboardOverviewVo {

    @Schema(description = "统计窗口天数")
    private Integer days;

    @Schema(description = "生成时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime generatedAt;

    @Schema(description = "核心指标")
    private DashboardKpiVo kpi;

    @Schema(description = "趋势图数据")
    private DashboardTrendVo trend;

    @Schema(description = "分布图数据")
    private DashboardDistributionVo distribution;
}
