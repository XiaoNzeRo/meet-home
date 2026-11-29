package com.jxufe.nzy.lease.web.admin.controller.dashboard;

import com.jxufe.nzy.lease.common.result.Result;
import com.jxufe.nzy.lease.web.admin.service.DashboardService;
import com.jxufe.nzy.lease.web.admin.vo.dashboard.DashboardOverviewVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 首页看板接口。
 */
@Tag(name = "运营看板")
@RestController
@RequestMapping("/admin/dashboard")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @Operation(summary = "获取首页运营看板总览")
    @GetMapping("overview")
    public Result<DashboardOverviewVo> overview(@RequestParam(required = false) Integer days) {
        return Result.ok(dashboardService.getOverview(days));
    }
}
