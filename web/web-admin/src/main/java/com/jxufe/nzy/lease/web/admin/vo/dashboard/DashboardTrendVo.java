package com.jxufe.nzy.lease.web.admin.vo.dashboard;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * 趋势图数据。
 */
@Data
@Schema(description = "趋势图数据")
public class DashboardTrendVo {

    @Schema(description = "日期序列")
    private List<String> dates = new ArrayList<>();

    @Schema(description = "新增用户数")
    private List<Long> newUserCounts = new ArrayList<>();

    @Schema(description = "新增租约数")
    private List<Long> newLeaseCounts = new ArrayList<>();

    @Schema(description = "已收款金额")
    private List<BigDecimal> paidAmounts = new ArrayList<>();

    @Schema(description = "新增报修数")
    private List<Long> newRepairCounts = new ArrayList<>();

    @Schema(description = "新增举报数")
    private List<Long> newReportCounts = new ArrayList<>();
}
