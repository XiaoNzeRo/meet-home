package com.jxufe.nzy.lease.web.admin.mapper;

import com.jxufe.nzy.lease.web.admin.vo.dashboard.DashboardKpiVo;
import com.jxufe.nzy.lease.web.admin.vo.dashboard.DashboardPieItemVo;
import org.apache.ibatis.annotations.MapKey;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 首页看板聚合查询 Mapper。
 */
public interface DashboardMapper {

    DashboardKpiVo selectKpi(@Param("occupiedStatuses") List<Integer> occupiedStatuses,
                             @Param("apartmentReleasedStatus") Integer apartmentReleasedStatus,
                             @Param("postNormalStatus") Integer postNormalStatus,
                             @Param("postBannedStatus") Integer postBannedStatus,
                             @Param("pendingBillStatus") Integer pendingBillStatus,
                             @Param("paidBillStatus") Integer paidBillStatus,
                             @Param("monthStart") LocalDateTime monthStart,
                             @Param("nextMonthStart") LocalDateTime nextMonthStart,
                             @Param("repairPendingStatuses") List<Integer> repairPendingStatuses,
                             @Param("reportPendingStatus") Integer reportPendingStatus,
                             @Param("appointmentWaitingStatus") Integer appointmentWaitingStatus);

    @MapKey("dt")
    List<Map<String, Object>> listUserTrend(@Param("startTime") LocalDateTime startTime,
                                            @Param("endTime") LocalDateTime endTime);

    @MapKey("dt")
    List<Map<String, Object>> listLeaseTrend(@Param("startTime") LocalDateTime startTime,
                                             @Param("endTime") LocalDateTime endTime);

    @MapKey("dt")
    List<Map<String, Object>> listPaidAmountTrend(@Param("paidBillStatus") Integer paidBillStatus,
                                                  @Param("startTime") LocalDateTime startTime,
                                                  @Param("endTime") LocalDateTime endTime);

    @MapKey("dt")
    List<Map<String, Object>> listRepairTrend(@Param("startTime") LocalDateTime startTime,
                                              @Param("endTime") LocalDateTime endTime);
    @MapKey("dt")
    List<Map<String, Object>> listReportTrend(@Param("startTime") LocalDateTime startTime,
                                              @Param("endTime") LocalDateTime endTime);

    List<DashboardPieItemVo> listPaymentBizAmount(@Param("paidBillStatus") Integer paidBillStatus,
                                                  @Param("startTime") LocalDateTime startTime,
                                                  @Param("endTime") LocalDateTime endTime);

    List<DashboardPieItemVo> listRepairStatusCount();

    List<DashboardPieItemVo> listReportStatusCount();
}
