package com.jxufe.nzy.lease.web.admin.vo.dashboard;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * 分布图数据。
 */
@Data
@Schema(description = "分布图数据")
public class DashboardDistributionVo {

    @Schema(description = "账单业务金额分布")
    private List<DashboardPieItemVo> paymentBizAmount = new ArrayList<>();

    @Schema(description = "报修状态分布")
    private List<DashboardPieItemVo> repairStatusCount = new ArrayList<>();

    @Schema(description = "举报处理状态分布")
    private List<DashboardPieItemVo> reportStatusCount = new ArrayList<>();
}
