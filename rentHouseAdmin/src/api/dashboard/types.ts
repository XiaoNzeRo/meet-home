export interface DashboardPieItem {
  code: number
  name: string
  value: number
}

export interface DashboardKpi {
  userTotal: number
  apartmentTotal: number
  apartmentReleasedTotal: number
  roomTotal: number
  occupiedRoomTotal: number
  occupancyRate: number
  leaseActiveTotal: number
  pendingBillCount: number
  pendingBillAmount: number
  paidOrderMonthCount: number
  paidAmountMonth: number
  repairPendingCount: number
  reportPendingCount: number
  appointmentWaitingCount: number
  postTotal: number
  postNormalTotal: number
  postBannedTotal: number
}

export interface DashboardTrend {
  dates: string[]
  newUserCounts: number[]
  newLeaseCounts: number[]
  paidAmounts: number[]
  newRepairCounts: number[]
  newReportCounts: number[]
}

export interface DashboardDistribution {
  paymentBizAmount: DashboardPieItem[]
  repairStatusCount: DashboardPieItem[]
  reportStatusCount: DashboardPieItem[]
}

export interface DashboardOverview {
  days: number
  generatedAt: string
  kpi: DashboardKpi
  trend: DashboardTrend
  distribution: DashboardDistribution
}
