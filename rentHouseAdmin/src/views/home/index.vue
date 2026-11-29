<template>
  <div class="home container">
    <el-card shadow="hover" class="welcome-card">
      <div class="page-header">
        <el-avatar :size="60" :src="userInfo.avatarUrl || logoPng" />
        <div class="page-header-tip">
          <p class="page-header-tip-title">
            {{ timeFix() }}{{ userInfo?.name }}，{{ welcome() }}
          </p>
          <p class="page-header-tip-desc">
            {{ getEnvByName('VITE_APP_TITLE') }}
          </p>
        </div>
        <div class="page-header-visual">
          <SvgIcon name="welcome" size="120px" />
        </div>
      </div>
    </el-card>

    <el-card class="dashboard-card">
      <template #header>
        <div class="dashboard-header">
          <div>
            <p class="dashboard-title">运营看板</p>
            <p class="dashboard-subtitle">
              数据生成时间：{{ overview?.generatedAt || '--' }}
            </p>
          </div>
          <div class="dashboard-actions">
            <el-radio-group v-model="selectedDays" size="small" @change="handleDaysChange">
              <el-radio-button :label="7">近7天</el-radio-button>
              <el-radio-button :label="30">近30天</el-radio-button>
            </el-radio-group>
            <el-button type="primary" plain :icon="Refresh" :loading="loading" @click="loadOverview">
              刷新
            </el-button>
          </div>
        </div>
      </template>

      <el-skeleton :loading="loading && !overview" animated>
        <template #template>
          <div class="kpi-grid">
            <el-skeleton-item
              v-for="index in 8"
              :key="index"
              variant="rect"
              style="height: 100px; border-radius: 10px"
            />
          </div>
        </template>

        <template #default>
          <el-alert
            v-if="errorMessage"
            class="error-alert"
            type="error"
            :closable="false"
            :title="errorMessage"
            show-icon
          />

          <template v-if="overview">
            <div class="kpi-grid">
              <div class="kpi-item" v-for="item in kpiCards" :key="item.title">
                <p class="kpi-title">{{ item.title }}</p>
                <p class="kpi-value">{{ item.value }}</p>
                <p class="kpi-desc">{{ item.desc }}</p>
              </div>
            </div>

            <div class="chart-grid">
              <el-card shadow="never" class="chart-card">
                <template #header>
                  <span>新增用户 vs 新增租约</span>
                </template>
                <div ref="userLeaseChartRef" class="chart-box"></div>
              </el-card>
              <el-card shadow="never" class="chart-card">
                <template #header>
                  <span>已收款金额趋势</span>
                </template>
                <div ref="paidAmountChartRef" class="chart-box"></div>
              </el-card>
              <el-card shadow="never" class="chart-card">
                <template #header>
                  <span>报修新增 vs 举报新增</span>
                </template>
                <div ref="repairReportChartRef" class="chart-box"></div>
              </el-card>
            </div>

            <div class="chart-grid">
              <el-card shadow="never" class="chart-card">
                <template #header>
                  <span>账单业务金额占比</span>
                </template>
                <div ref="paymentBizChartRef" class="chart-box"></div>
              </el-card>
              <el-card shadow="never" class="chart-card">
                <template #header>
                  <span>报修状态分布</span>
                </template>
                <div ref="repairStatusChartRef" class="chart-box"></div>
              </el-card>
              <el-card shadow="never" class="chart-card">
                <template #header>
                  <span>举报处理分布</span>
                </template>
                <div ref="reportStatusChartRef" class="chart-box"></div>
              </el-card>
            </div>
          </template>

          <el-empty v-else description="暂无看板数据" />
        </template>
      </el-skeleton>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { computed, nextTick, onBeforeUnmount, onMounted, ref } from 'vue'
import * as echarts from 'echarts'
import { Refresh } from '@element-plus/icons-vue'
import { useUserStore } from '@/store/modules/user'
import { timeFix, welcome } from '@/utils/index'
import SvgIcon from '@/components/SvgIcon/src/SvgIcon.vue'
import { getEnvByName } from '@/utils/getEnv'
import logoPng from '@/assets/images/logo.png'
import { getDashboardOverview } from '@/api/dashboard'
import type { DashboardOverview, DashboardPieItem } from '@/api/dashboard/types'

type Days = 7 | 30
type ChartKey =
  | 'userLease'
  | 'paidAmount'
  | 'repairReport'
  | 'paymentBiz'
  | 'repairStatus'
  | 'reportStatus'

const userStore = useUserStore()
const userInfo = userStore.userInfo

const selectedDays = ref<Days>(30)
const loading = ref(false)
const errorMessage = ref('')
const overview = ref<DashboardOverview | null>(null)
let requestSeq = 0

const userLeaseChartRef = ref<HTMLDivElement | null>(null)
const paidAmountChartRef = ref<HTMLDivElement | null>(null)
const repairReportChartRef = ref<HTMLDivElement | null>(null)
const paymentBizChartRef = ref<HTMLDivElement | null>(null)
const repairStatusChartRef = ref<HTMLDivElement | null>(null)
const reportStatusChartRef = ref<HTMLDivElement | null>(null)

const chartInstances: Partial<Record<ChartKey, echarts.ECharts>> = {}

const trendData = computed(() => {
  return (
    overview.value?.trend || {
      dates: [],
      newUserCounts: [],
      newLeaseCounts: [],
      paidAmounts: [],
      newRepairCounts: [],
      newReportCounts: [],
    }
  )
})

const distributionData = computed(() => {
  return (
    overview.value?.distribution || {
      paymentBizAmount: [],
      repairStatusCount: [],
      reportStatusCount: [],
    }
  )
})

const kpiCards = computed(() => {
  const kpi = overview.value?.kpi
  if (!kpi) return []
  return [
    {
      title: '用户总数',
      value: formatCount(kpi.userTotal),
      desc: '累计注册用户',
    },
    {
      title: '公寓规模',
      value: `${formatCount(kpi.apartmentReleasedTotal)}/${formatCount(kpi.apartmentTotal)}`,
      desc: '已发布/总公寓',
    },
    {
      title: '房间入住率',
      value: `${formatNumber(kpi.occupancyRate, 2)}%`,
      desc: `${formatCount(kpi.occupiedRoomTotal)} / ${formatCount(kpi.roomTotal)}`,
    },
    {
      title: '生效租约',
      value: formatCount(kpi.leaseActiveTotal),
      desc: '当前占用状态租约',
    },
    {
      title: '待支付账单',
      value: formatCount(kpi.pendingBillCount),
      desc: `金额 ${formatAmount(kpi.pendingBillAmount)} 元`,
    },
    {
      title: '本月已收',
      value: formatAmount(kpi.paidAmountMonth),
      desc: `${formatCount(kpi.paidOrderMonthCount)} 笔已支付`,
    },
    {
      title: '待处理报修',
      value: formatCount(kpi.repairPendingCount),
      desc: '待审核/待预约/已预约/待验收',
    },
    {
      title: '待处理举报',
      value: formatCount(kpi.reportPendingCount),
      desc: '社区治理待办',
    },
    {
      title: '待看房预约',
      value: formatCount(kpi.appointmentWaitingCount),
      desc: '当前待看房记录',
    },
    {
      title: '帖子状态',
      value: `${formatCount(kpi.postNormalTotal)}/${formatCount(kpi.postBannedTotal)}`,
      desc: `正常/封禁（总 ${formatCount(kpi.postTotal)}）`,
    },
  ]
})

const handleDaysChange = async () => {
  await loadOverview()
}

const loadOverview = async () => {
  const currentSeq = ++requestSeq
  loading.value = true
  errorMessage.value = ''
  try {
    const { data } = await getDashboardOverview(selectedDays.value)
    if (currentSeq !== requestSeq) return
    overview.value = data
    await nextTick()
    renderCharts()
  } catch (error: any) {
    if (currentSeq !== requestSeq) return
    errorMessage.value = resolveErrorMessage(error)
    if (!overview.value) {
      disposeAllCharts()
    }
  } finally {
    if (currentSeq === requestSeq) {
      loading.value = false
    }
  }
}

const resolveErrorMessage = (error: any) => {
  return (
    error?.message ||
    error?.data?.message ||
    error?.response?.data?.message ||
    '运营看板加载失败，请稍后重试'
  )
}

const initChart = (key: ChartKey, dom: HTMLDivElement | null) => {
  if (!dom) return null
  if (chartInstances[key]) {
    chartInstances[key]?.dispose()
  }
  const instance = echarts.init(dom)
  chartInstances[key] = instance
  return instance
}

const buildLineOption = (
  dates: string[],
  series: Array<{ name: string; data: number[]; color: string }>,
) => {
  return {
    tooltip: { trigger: 'axis' },
    legend: { top: 8 },
    grid: { left: 40, right: 20, top: 45, bottom: 35 },
    xAxis: {
      type: 'category',
      data: dates,
      axisLabel: { color: '#64748b' },
      axisLine: { lineStyle: { color: '#d7dce2' } },
    },
    yAxis: {
      type: 'value',
      axisLabel: { color: '#64748b' },
      splitLine: { lineStyle: { color: '#edf1f5' } },
    },
    series: series.map((item) => ({
      name: item.name,
      type: 'line',
      smooth: true,
      showSymbol: false,
      lineStyle: { width: 2, color: item.color },
      itemStyle: { color: item.color },
      areaStyle: { opacity: 0.08, color: item.color },
      data: item.data,
    })),
  }
}

const buildBarOption = (dates: string[], data: number[]) => {
  return {
    tooltip: {
      trigger: 'axis',
      axisPointer: { type: 'shadow' },
      valueFormatter: (value: number) => `${formatAmount(value)} 元`,
    },
    grid: { left: 50, right: 20, top: 35, bottom: 35 },
    xAxis: {
      type: 'category',
      data: dates,
      axisLabel: { color: '#64748b' },
      axisLine: { lineStyle: { color: '#d7dce2' } },
    },
    yAxis: {
      type: 'value',
      axisLabel: {
        color: '#64748b',
        formatter: (value: number) => `${formatNumber(value, 0)}`,
      },
      splitLine: { lineStyle: { color: '#edf1f5' } },
    },
    series: [
      {
        name: '已收款',
        type: 'bar',
        barMaxWidth: 26,
        itemStyle: { color: '#2f7df6', borderRadius: [4, 4, 0, 0] },
        data,
      },
    ],
  }
}

const buildNoDataOption = () => {
  return {
    title: {
      text: '暂无数据',
      left: 'center',
      top: 'center',
      textStyle: { color: '#94a3b8', fontSize: 14, fontWeight: 500 },
    },
    xAxis: { show: false },
    yAxis: { show: false },
    series: [],
  }
}

const buildPieOption = (data: DashboardPieItem[]) => {
  const seriesData = (data || [])
    .map((item) => ({
      name: item.name || `类型${item.code ?? ''}`,
      value: Number(item.value || 0),
    }))
    .filter((item) => item.value > 0)

  if (!seriesData.length) {
    return {
      title: {
        text: '暂无数据',
        left: 'center',
        top: 'center',
        textStyle: { color: '#94a3b8', fontSize: 14, fontWeight: 500 },
      },
      series: [],
    }
  }

  return {
    tooltip: { trigger: 'item' },
    legend: { bottom: 0 },
    series: [
      {
        type: 'pie',
        radius: ['45%', '72%'],
        center: ['50%', '42%'],
        avoidLabelOverlap: true,
        itemStyle: {
          borderRadius: 6,
          borderColor: '#fff',
          borderWidth: 2,
        },
        label: { formatter: '{b}: {d}%' },
        data: seriesData,
      },
    ],
  }
}

const renderCharts = () => {
  renderUserLeaseChart()
  renderPaidAmountChart()
  renderRepairReportChart()
  renderPaymentBizChart()
  renderRepairStatusChart()
  renderReportStatusChart()
}

const renderUserLeaseChart = () => {
  const chart = initChart('userLease', userLeaseChartRef.value)
  if (!chart) return
  const dates = trendData.value.dates || []
  if (!dates.length) {
    chart.setOption(buildNoDataOption(), true)
    return
  }
  const userCounts = toNumberArray(trendData.value.newUserCounts)
  const leaseCounts = toNumberArray(trendData.value.newLeaseCounts)
  chart.setOption(
    buildLineOption(dates, [
      { name: '新增用户', data: userCounts, color: '#2f7df6' },
      { name: '新增租约', data: leaseCounts, color: '#12b886' },
    ]),
    true,
  )
}

const renderPaidAmountChart = () => {
  const chart = initChart('paidAmount', paidAmountChartRef.value)
  if (!chart) return
  const dates = trendData.value.dates || []
  if (!dates.length) {
    chart.setOption(buildNoDataOption(), true)
    return
  }
  const paidAmounts = toNumberArray(trendData.value.paidAmounts)
  chart.setOption(buildBarOption(dates, paidAmounts), true)
}

const renderRepairReportChart = () => {
  const chart = initChart('repairReport', repairReportChartRef.value)
  if (!chart) return
  const dates = trendData.value.dates || []
  if (!dates.length) {
    chart.setOption(buildNoDataOption(), true)
    return
  }
  const repairCounts = toNumberArray(trendData.value.newRepairCounts)
  const reportCounts = toNumberArray(trendData.value.newReportCounts)
  chart.setOption(
    buildLineOption(dates, [
      { name: '新增报修', data: repairCounts, color: '#f59f00' },
      { name: '新增举报', data: reportCounts, color: '#fa5252' },
    ]),
    true,
  )
}

const renderPaymentBizChart = () => {
  const chart = initChart('paymentBiz', paymentBizChartRef.value)
  if (!chart) return
  chart.setOption(buildPieOption(distributionData.value.paymentBizAmount || []), true)
}

const renderRepairStatusChart = () => {
  const chart = initChart('repairStatus', repairStatusChartRef.value)
  if (!chart) return
  chart.setOption(buildPieOption(distributionData.value.repairStatusCount || []), true)
}

const renderReportStatusChart = () => {
  const chart = initChart('reportStatus', reportStatusChartRef.value)
  if (!chart) return
  chart.setOption(buildPieOption(distributionData.value.reportStatusCount || []), true)
}

const toNumberArray = (values: Array<number | string> = []) => {
  return values.map((item) => Number(item || 0))
}

const formatCount = (value: number | string) => {
  return Number(value || 0).toLocaleString('zh-CN')
}

const formatNumber = (value: number | string, digits = 0) => {
  return Number(value || 0).toLocaleString('zh-CN', {
    minimumFractionDigits: digits,
    maximumFractionDigits: digits,
  })
}

const formatAmount = (value: number | string) => {
  return Number(value || 0).toLocaleString('zh-CN', {
    minimumFractionDigits: 2,
    maximumFractionDigits: 2,
  })
}

const handleResize = () => {
  Object.values(chartInstances).forEach((chart) => chart?.resize())
}

const disposeAllCharts = () => {
  Object.keys(chartInstances).forEach((key) => {
    const chartKey = key as ChartKey
    chartInstances[chartKey]?.dispose()
    delete chartInstances[chartKey]
  })
}

onMounted(() => {
  loadOverview()
  window.addEventListener('resize', handleResize)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', handleResize)
  disposeAllCharts()
})
</script>

<style scoped lang="scss">
.home {
  display: flex;
  flex-direction: column;
  gap: 16px;

  .welcome-card {
    .page-header {
      display: flex;
      align-items: center;
      justify-content: space-between;

      .page-header-tip {
        flex: 1;
        margin-left: 20px;
      }

      .page-header-tip-title {
        margin-bottom: 12px;
        font-size: 20px;
        font-weight: 700;
        color: #3c4a54;
      }

      .page-header-tip-desc {
        min-height: 20px;
        font-size: 14px;
        color: #808695;
      }

      .page-header-visual {
        width: 140px;
        display: flex;
        justify-content: center;
        opacity: 0.9;
      }
    }
  }

  .dashboard-card {
    .dashboard-header {
      display: flex;
      align-items: center;
      justify-content: space-between;
      gap: 12px;
      flex-wrap: wrap;
    }

    .dashboard-title {
      margin: 0;
      font-size: 18px;
      font-weight: 700;
      color: #1f2937;
    }

    .dashboard-subtitle {
      margin: 6px 0 0;
      font-size: 12px;
      color: #94a3b8;
    }

    .dashboard-actions {
      display: flex;
      align-items: center;
      gap: 12px;
    }

    .error-alert {
      margin-bottom: 14px;
    }

    .kpi-grid {
      display: grid;
      grid-template-columns: repeat(auto-fill, minmax(220px, 1fr));
      gap: 12px;
      margin-bottom: 14px;
    }

    .kpi-item {
      border: 1px solid #e5eaf1;
      border-radius: 10px;
      padding: 14px 16px;
      background: linear-gradient(180deg, #ffffff 0%, #f9fbff 100%);
      transition: all 0.2s ease;

      &:hover {
        border-color: #cdd7e6;
        transform: translateY(-2px);
      }

      .kpi-title {
        margin: 0;
        font-size: 13px;
        color: #64748b;
      }

      .kpi-value {
        margin: 10px 0 6px;
        font-size: 24px;
        line-height: 1.2;
        color: #0f172a;
        font-weight: 700;
      }

      .kpi-desc {
        margin: 0;
        font-size: 12px;
        color: #94a3b8;
      }
    }

    .chart-grid {
      display: grid;
      grid-template-columns: repeat(3, minmax(0, 1fr));
      gap: 12px;
      margin-bottom: 12px;
    }

    .chart-card {
      border: 1px solid #e8edf4;
    }

    .chart-box {
      width: 100%;
      height: 300px;
    }
  }
}

@media (max-width: 1500px) {
  .home .dashboard-card .chart-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}

@media (max-width: 960px) {
  .home {
    .welcome-card .page-header-visual {
      display: none;
    }

    .dashboard-card .chart-grid {
      grid-template-columns: minmax(0, 1fr);
    }
  }
}
</style>
