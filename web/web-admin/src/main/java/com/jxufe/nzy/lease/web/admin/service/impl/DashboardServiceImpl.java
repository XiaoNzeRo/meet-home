package com.jxufe.nzy.lease.web.admin.service.impl;

import com.jxufe.nzy.lease.model.enums.AppointmentStatus;
import com.jxufe.nzy.lease.model.enums.LeaseStatus;
import com.jxufe.nzy.lease.model.enums.PayBizType;
import com.jxufe.nzy.lease.model.enums.PayOrderStatus;
import com.jxufe.nzy.lease.model.enums.PostReportStatus;
import com.jxufe.nzy.lease.model.enums.PostStatus;
import com.jxufe.nzy.lease.model.enums.ReleaseStatus;
import com.jxufe.nzy.lease.model.enums.RepairOrderStatus;
import com.jxufe.nzy.lease.web.admin.mapper.DashboardMapper;
import com.jxufe.nzy.lease.web.admin.service.DashboardService;
import com.jxufe.nzy.lease.web.admin.vo.dashboard.DashboardDistributionVo;
import com.jxufe.nzy.lease.web.admin.vo.dashboard.DashboardKpiVo;
import com.jxufe.nzy.lease.web.admin.vo.dashboard.DashboardOverviewVo;
import com.jxufe.nzy.lease.web.admin.vo.dashboard.DashboardPieItemVo;
import com.jxufe.nzy.lease.web.admin.vo.dashboard.DashboardTrendVo;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 首页看板服务实现。
 */
@Service
public class DashboardServiceImpl implements DashboardService {

    private static final int DEFAULT_DAYS = 30;
    private static final int DAYS_7 = 7;
    private static final int DAYS_30 = 30;

    private final DashboardMapper dashboardMapper;

    public DashboardServiceImpl(DashboardMapper dashboardMapper) {
        this.dashboardMapper = dashboardMapper;
    }

    @Override
    public DashboardOverviewVo getOverview(Integer days) {
        int safeDays = normalizeDays(days);
        LocalDate today = LocalDate.now();
        LocalDate startDate = today.minusDays(safeDays - 1L);
        LocalDateTime startTime = startDate.atStartOfDay();
        LocalDateTime endTime = today.plusDays(1L).atStartOfDay();

        LocalDate monthStartDate = today.withDayOfMonth(1);
        LocalDateTime monthStart = monthStartDate.atStartOfDay();
        LocalDateTime nextMonthStart = monthStartDate.plusMonths(1L).atStartOfDay();

        List<Integer> occupiedStatuses = LeaseStatus.getOccupiedStatuses()
                .stream()
                .map(LeaseStatus::getCode)
                .collect(Collectors.toList());
        List<Integer> repairPendingStatuses = Arrays.asList(
                RepairOrderStatus.WAIT_AUDIT.getCode(),
                RepairOrderStatus.WAIT_SCHEDULE.getCode(),
                RepairOrderStatus.SCHEDULED.getCode(),
                RepairOrderStatus.WAIT_ACCEPTANCE.getCode()
        );

        DashboardKpiVo kpi = dashboardMapper.selectKpi(
                occupiedStatuses,
                ReleaseStatus.RELEASED.getCode(),
                PostStatus.NORMAL.getCode(),
                PostStatus.BANNED.getCode(),
                PayOrderStatus.PENDING.getCode(),
                PayOrderStatus.PAID.getCode(),
                monthStart,
                nextMonthStart,
                repairPendingStatuses,
                PostReportStatus.PENDING.getCode(),
                AppointmentStatus.WAITING.getCode()
        );
        kpi = normalizeKpi(kpi);

        DashboardTrendVo trend = buildTrend(safeDays, startDate, startTime, endTime);
        DashboardDistributionVo distribution = buildDistribution(startTime, endTime);

        DashboardOverviewVo overview = new DashboardOverviewVo();
        overview.setDays(safeDays);
        overview.setGeneratedAt(LocalDateTime.now());
        overview.setKpi(kpi);
        overview.setTrend(trend);
        overview.setDistribution(distribution);
        return overview;
    }

    private int normalizeDays(Integer days) {
        if (Objects.equals(days, DAYS_7) || Objects.equals(days, DAYS_30)) {
            return days;
        }
        return DEFAULT_DAYS;
    }

    private DashboardKpiVo normalizeKpi(DashboardKpiVo kpi) {
        if (kpi == null) {
            kpi = new DashboardKpiVo();
        }
        kpi.setUserTotal(nullToZero(kpi.getUserTotal()));
        kpi.setApartmentTotal(nullToZero(kpi.getApartmentTotal()));
        kpi.setApartmentReleasedTotal(nullToZero(kpi.getApartmentReleasedTotal()));
        kpi.setRoomTotal(nullToZero(kpi.getRoomTotal()));
        kpi.setOccupiedRoomTotal(nullToZero(kpi.getOccupiedRoomTotal()));
        kpi.setLeaseActiveTotal(nullToZero(kpi.getLeaseActiveTotal()));
        kpi.setPendingBillCount(nullToZero(kpi.getPendingBillCount()));
        kpi.setPendingBillAmount(nullToZero(kpi.getPendingBillAmount()));
        kpi.setPaidOrderMonthCount(nullToZero(kpi.getPaidOrderMonthCount()));
        kpi.setPaidAmountMonth(nullToZero(kpi.getPaidAmountMonth()));
        kpi.setRepairPendingCount(nullToZero(kpi.getRepairPendingCount()));
        kpi.setReportPendingCount(nullToZero(kpi.getReportPendingCount()));
        kpi.setAppointmentWaitingCount(nullToZero(kpi.getAppointmentWaitingCount()));
        kpi.setPostTotal(nullToZero(kpi.getPostTotal()));
        kpi.setPostNormalTotal(nullToZero(kpi.getPostNormalTotal()));
        kpi.setPostBannedTotal(nullToZero(kpi.getPostBannedTotal()));

        if (kpi.getRoomTotal() <= 0L) {
            kpi.setOccupancyRate(BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP));
            return kpi;
        }
        BigDecimal occupancyRate = BigDecimal.valueOf(kpi.getOccupiedRoomTotal())
                .multiply(BigDecimal.valueOf(100))
                .divide(BigDecimal.valueOf(kpi.getRoomTotal()), 2, RoundingMode.HALF_UP);
        kpi.setOccupancyRate(occupancyRate);
        return kpi;
    }

    private DashboardTrendVo buildTrend(int days,
                                        LocalDate startDate,
                                        LocalDateTime startTime,
                                        LocalDateTime endTime) {
        Map<String, Long> userTrendMap = toLongTrendMap(dashboardMapper.listUserTrend(startTime, endTime));
        Map<String, Long> leaseTrendMap = toLongTrendMap(dashboardMapper.listLeaseTrend(startTime, endTime));
        Map<String, BigDecimal> paidAmountTrendMap =
                toAmountTrendMap(dashboardMapper.listPaidAmountTrend(PayOrderStatus.PAID.getCode(), startTime, endTime));
        Map<String, Long> repairTrendMap = toLongTrendMap(dashboardMapper.listRepairTrend(startTime, endTime));
        Map<String, Long> reportTrendMap = toLongTrendMap(dashboardMapper.listReportTrend(startTime, endTime));

        List<String> dates = new ArrayList<>();
        List<Long> newUserCounts = new ArrayList<>();
        List<Long> newLeaseCounts = new ArrayList<>();
        List<BigDecimal> paidAmounts = new ArrayList<>();
        List<Long> newRepairCounts = new ArrayList<>();
        List<Long> newReportCounts = new ArrayList<>();

        for (int i = 0; i < days; i++) {
            String dateText = startDate.plusDays(i).toString();
            dates.add(dateText);
            newUserCounts.add(userTrendMap.getOrDefault(dateText, 0L));
            newLeaseCounts.add(leaseTrendMap.getOrDefault(dateText, 0L));
            paidAmounts.add(paidAmountTrendMap.getOrDefault(dateText, BigDecimal.ZERO));
            newRepairCounts.add(repairTrendMap.getOrDefault(dateText, 0L));
            newReportCounts.add(reportTrendMap.getOrDefault(dateText, 0L));
        }

        DashboardTrendVo trendVo = new DashboardTrendVo();
        trendVo.setDates(dates);
        trendVo.setNewUserCounts(newUserCounts);
        trendVo.setNewLeaseCounts(newLeaseCounts);
        trendVo.setPaidAmounts(paidAmounts);
        trendVo.setNewRepairCounts(newRepairCounts);
        trendVo.setNewReportCounts(newReportCounts);
        return trendVo;
    }

    private DashboardDistributionVo buildDistribution(LocalDateTime startTime, LocalDateTime endTime) {
        List<DashboardPieItemVo> paymentBizAmount =
                normalizePieList(dashboardMapper.listPaymentBizAmount(PayOrderStatus.PAID.getCode(), startTime, endTime));
        List<DashboardPieItemVo> repairStatusCount = normalizePieList(dashboardMapper.listRepairStatusCount());
        List<DashboardPieItemVo> reportStatusCount = normalizePieList(dashboardMapper.listReportStatusCount());

        paymentBizAmount.forEach(item -> item.setName(getPayBizTypeName(item.getCode())));
        repairStatusCount.forEach(item -> item.setName(getRepairStatusName(item.getCode())));
        reportStatusCount.forEach(item -> item.setName(getReportStatusName(item.getCode())));

        DashboardDistributionVo distributionVo = new DashboardDistributionVo();
        distributionVo.setPaymentBizAmount(paymentBizAmount);
        distributionVo.setRepairStatusCount(repairStatusCount);
        distributionVo.setReportStatusCount(reportStatusCount);
        return distributionVo;
    }

    private List<DashboardPieItemVo> normalizePieList(List<DashboardPieItemVo> source) {
        if (CollectionUtils.isEmpty(source)) {
            return new ArrayList<>();
        }
        source.forEach(item -> {
            if (item.getValue() == null) {
                item.setValue(BigDecimal.ZERO);
            }
        });
        return source;
    }

    private Map<String, Long> toLongTrendMap(List<Map<String, Object>> rows) {
        Map<String, Long> result = new HashMap<>();
        if (CollectionUtils.isEmpty(rows)) {
            return result;
        }
        for (Map<String, Object> row : rows) {
            String date = row.get("dt") == null ? null : row.get("dt").toString();
            if (date == null) {
                continue;
            }
            result.put(date, parseLong(row.get("val")));
        }
        return result;
    }

    private Map<String, BigDecimal> toAmountTrendMap(List<Map<String, Object>> rows) {
        Map<String, BigDecimal> result = new HashMap<>();
        if (CollectionUtils.isEmpty(rows)) {
            return result;
        }
        for (Map<String, Object> row : rows) {
            String date = row.get("dt") == null ? null : row.get("dt").toString();
            if (date == null) {
                continue;
            }
            result.put(date, parseBigDecimal(row.get("val")));
        }
        return result;
    }

    private Long parseLong(Object value) {
        if (value == null) {
            return 0L;
        }
        if (value instanceof Number) {
            return ((Number) value).longValue();
        }
        try {
            return Long.parseLong(value.toString());
        } catch (Exception e) {
            return 0L;
        }
    }

    private BigDecimal parseBigDecimal(Object value) {
        if (value == null) {
            return BigDecimal.ZERO;
        }
        if (value instanceof BigDecimal) {
            return (BigDecimal) value;
        }
        if (value instanceof Number) {
            return BigDecimal.valueOf(((Number) value).doubleValue());
        }
        try {
            return new BigDecimal(value.toString());
        } catch (Exception e) {
            return BigDecimal.ZERO;
        }
    }

    private Long nullToZero(Long value) {
        return value == null ? 0L : value;
    }

    private BigDecimal nullToZero(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }

    private String getPayBizTypeName(Integer code) {
        if (code == null) {
            return "未知类型";
        }
        PayBizType bizType = PayBizType.parseBizType(code);
        return bizType == null ? "类型#" + code : bizType.getName();
    }

    private String getRepairStatusName(Integer code) {
        if (code == null) {
            return "未知状态";
        }
        for (RepairOrderStatus status : RepairOrderStatus.values()) {
            if (code.equals(status.getCode())) {
                return status.getName();
            }
        }
        return "状态#" + code;
    }

    private String getReportStatusName(Integer code) {
        if (code == null) {
            return "未知状态";
        }
        for (PostReportStatus status : PostReportStatus.values()) {
            if (code.equals(status.getCode())) {
                return status.getName();
            }
        }
        return "状态#" + code;
    }
}
