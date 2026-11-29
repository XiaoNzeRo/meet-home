package com.jxufe.nzy.lease.web.admin.service;

import com.jxufe.nzy.lease.web.admin.vo.dashboard.DashboardOverviewVo;

/**
 * 首页看板服务。
 */
public interface DashboardService {

    /**
     * 获取运营看板总览。
     *
     * @param days 统计天数，仅支持 7/30，非法值按 30 处理
     */
    DashboardOverviewVo getOverview(Integer days);
}
