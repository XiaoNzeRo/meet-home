<template>
  <el-card>
    <ProTable
      ref="proTable"
      :dataCallback="dataCallback"
      :columns="columns"
      :requestApi="getRepairOrderList"
      :initParam="initParam"
      :stripe="true"
    >
      <!-- 表格操作 -->
      <template #operation="scope">
        <el-button
          type="primary"
          link
          icon="View"
          @click="openDetail(scope.row)"
        >
          详情
        </el-button>
        <el-button
          v-if="scope.row.status === RepairStatus.WAIT_AUDIT"
          type="success"
          link
          icon="CircleCheck"
          @click="openAudit(scope.row)"
        >
          审核
        </el-button>
        <el-button
          v-if="scope.row.status === RepairStatus.WAIT_SCHEDULE"
          type="warning"
          link
          icon="Calendar"
          @click="openSchedule(scope.row)"
        >
          预约
        </el-button>
        <el-button
          v-if="scope.row.status === RepairStatus.SCHEDULED"
          type="danger"
          link
          icon="Finished"
          @click="finishHandle(scope.row)"
        >
          完工
        </el-button>
      </template>
    </ProTable>
  </el-card>

  <!-- 审核弹窗 -->
  <el-dialog v-model="auditDialogVisible" title="审核报修" width="480px">
    <el-form :model="auditForm" label-width="90px">
      <el-form-item label="审核结果">
        <el-radio-group v-model="auditForm.approved">
          <el-radio :label="true">通过</el-radio>
          <el-radio :label="false">驳回</el-radio>
        </el-radio-group>
      </el-form-item>
      <el-form-item label="备注">
        <el-input
          v-model="auditForm.auditRemark"
          type="textarea"
          :rows="3"
          placeholder="若驳回请填写原因"
        />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="auditDialogVisible = false">取消</el-button>
      <el-button type="primary" @click="auditHandle">提交</el-button>
    </template>
  </el-dialog>

  <!-- 预约弹窗 -->
  <el-dialog v-model="scheduleDialogVisible" title="预约上门" width="520px">
    <el-form :model="scheduleForm" label-width="100px">
      <el-form-item label="上门时间">
        <el-date-picker
          v-model="scheduleForm.scheduledTime"
          type="datetime"
          value-format="YYYY-MM-DD HH:mm:ss"
          placeholder="请选择预约时间"
          style="width: 100%"
        />
      </el-form-item>
      <el-form-item label="维修人员">
        <el-input v-model="scheduleForm.maintainerName" placeholder="请输入姓名" />
      </el-form-item>
      <el-form-item label="联系电话">
        <el-input v-model="scheduleForm.maintainerPhone" placeholder="请输入电话" />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="scheduleDialogVisible = false">取消</el-button>
      <el-button type="primary" @click="scheduleHandle">确认</el-button>
    </template>
  </el-dialog>

  <!-- 详情弹窗 -->
  <el-dialog v-model="detailDialogVisible" title="报修详情" width="680px">
    <div v-if="detailInfo" class="detail-wrapper">
      <div class="detail-row">
        <div class="label">状态</div>
        <el-tag>{{ detailInfo.statusName || '—' }}</el-tag>
      </div>
      <div class="detail-row">
        <div class="label">公寓/房间</div>
        <div class="value">{{ detailInfo.apartmentName }} · {{ detailInfo.roomNumber }}房</div>
      </div>
      <div class="detail-row">
        <div class="label">联系人</div>
        <div class="value">{{ detailInfo.contactName }} {{ detailInfo.contactPhone }}</div>
      </div>
      <div class="detail-row">
        <div class="label">故障类别</div>
        <div class="value">{{ detailInfo.categoryName }}</div>
      </div>
      <div class="detail-row">
        <div class="label">问题描述</div>
        <div class="value">{{ detailInfo.description }}</div>
      </div>
      <div class="detail-row">
        <div class="label">期望上门</div>
        <div class="value">{{ formatTime(detailInfo.preferredVisitTime) }}</div>
      </div>
      <div class="detail-row" v-if="detailInfo.scheduledTime">
        <div class="label">预约上门</div>
        <div class="value">{{ formatTime(detailInfo.scheduledTime) }}</div>
      </div>
      <div class="detail-row" v-if="detailInfo.maintainerName">
        <div class="label">维修人员</div>
        <div class="value">{{ detailInfo.maintainerName }} {{ detailInfo.maintainerPhone }}</div>
      </div>
      <div class="detail-row" v-if="detailInfo.auditRemark">
        <div class="label">审核备注</div>
        <div class="value">{{ detailInfo.auditRemark }}</div>
      </div>

      <div class="detail-row" v-if="detailInfo.imageUrls?.length">
        <div class="label">照片</div>
        <div class="image-grid">
          <el-image
            v-for="(url, index) in detailInfo.imageUrls"
            :key="index"
            :src="url"
            fit="cover"
            :preview-src-list="detailInfo.imageUrls"
            preview-teleported
          />
        </div>
      </div>
    </div>
    <template #footer>
      <el-button type="primary" @click="detailDialogVisible = false">
        关闭
      </el-button>
    </template>
  </el-dialog>
</template>

<script setup lang="tsx">
import { onMounted, reactive, ref } from 'vue'
import { ColumnProps } from '@/components/ProTable/src/types'
import ProTable from '@/components/ProTable/src/ProTable.vue'
import {
  getApartmentListByDistrictId,
  getCityList,
  getDistrictList,
  getProvinceList,
} from '@/api/apartmentManagement'
import {
  ApartmentInterface,
  RegionInterface,
} from '@/api/apartmentManagement/types'
import {
  auditRepairOrder,
  finishRepairOrder,
  getRepairDetail,
  getRepairOrderList,
  getRepairStatusOptions,
  scheduleRepairOrder,
} from '@/api/rentManagement'
import type {
  RepairAuditParams,
  RepairOrderDetailInterface,
  RepairOrderInterface,
  RepairOrderListQueryInterface,
  RepairScheduleParams,
} from '@/api/rentManagement/types'
import { ElMessage, ElMessageBox } from 'element-plus'
import dayjs from 'dayjs'

// *获取 ProTable 元素
const proTable = ref<InstanceType<typeof ProTable>>()

// 状态码常量（仅用于逻辑判断，文案来自接口）
const RepairStatus = {
  WAIT_AUDIT: 1,
  REJECTED: 2,
  WAIT_SCHEDULE: 3,
  SCHEDULED: 4,
  WAIT_ACCEPTANCE: 5,
  COMPLETED: 6,
  CANCELED: 7,
}

// 地区数据
const areaInfo = reactive({
  provinceList: [] as RegionInterface[],
  provinceId: '',
  cityList: [] as RegionInterface[],
  cityId: '',
  districtList: [] as RegionInterface[],
  districtId: '',
  apartmentList: [] as ApartmentInterface[],
  apartmentId: '',
})

// 详情弹窗
const detailDialogVisible = ref(false)
const detailInfo = ref<RepairOrderDetailInterface | null>(null)

// 审核弹窗
const auditDialogVisible = ref(false)
const auditForm = reactive<RepairAuditParams>({
  id: '',
  approved: true,
  auditRemark: '',
})

// 预约弹窗
const scheduleDialogVisible = ref(false)
const scheduleForm = reactive<RepairScheduleParams>({
  id: '',
  scheduledTime: '',
  maintainerName: '',
  maintainerPhone: '',
})

// 状态枚举（带 Tag 类型）
const getRepairStatusEnum = async () => {
  const { data } = await getRepairStatusOptions()
  return {
    data: data.map((item) => ({
      ...item,
      tagType: getStatusTagType(item.value),
    })),
  }
}

// *表格配置项
const columns: ColumnProps[] = [
  {
    prop: 'contactName',
    label: '姓名',
    search: { el: 'input', props: { placeholder: '请输入姓名' } },
  },
  {
    prop: 'contactPhone',
    label: '手机',
    search: { el: 'input', props: { placeholder: '请输入手机号' } },
  },
  {
    prop: 'roomNumber',
    label: '房间号',
    search: { el: 'input', props: { placeholder: '请输入房间号' } },
  },
  {
    prop: 'provinceId',
    label: '省份',
    isShow: false,
    fieldNames: { label: 'name', value: 'id' },
    search: {
      el: 'select',
      render: () => {
        return (
          <el-select
            v-model={areaInfo.provinceId}
            placeholder="请选择省份"
            clearable
            key="provinceId"
            onChange={provinceChangeCallback}
            onClear={provinceClearCallback}
          >
            {areaInfo.provinceList.map((item) => (
              <el-option key={item.id} label={item.name} value={item.id}></el-option>
            ))}
          </el-select>
        )
      },
    },
  },
  {
    prop: 'cityId',
    label: '城市',
    isShow: false,
    fieldNames: { label: 'name', value: 'id' },
    search: {
      el: 'select',
      key: 'cityId',
      render: () => {
        return (
          <el-select
            v-model={areaInfo.cityId}
            placeholder="请选择城市"
            clearable
            key="cityId"
            onChange={cityChangeCallback}
            onClear={cityClearCallback}
          >
            {areaInfo.cityList.map((item) => (
              <el-option key={item.id} label={item.name} value={item.id}></el-option>
            ))}
          </el-select>
        )
      },
    },
  },
  {
    prop: 'districtId',
    label: '区域',
    isShow: false,
    fieldNames: { label: 'name', value: 'id' },
    search: {
      el: 'select',
      key: 'districtId',
      render: () => {
        return (
          <el-select
            v-model={areaInfo.districtId}
            placeholder="请选择区域"
            clearable
            onChange={districtChangeCallback}
            onClear={districtClearCallback}
          >
            {areaInfo.districtList.map((item) => (
              <el-option key={item.id} label={item.name} value={item.id}></el-option>
            ))}
          </el-select>
        )
      },
    },
  },
  {
    prop: 'apartmentId',
    label: '公寓',
    isShow: false,
    fieldNames: { label: 'name', value: 'id' },
    search: {
      el: 'select',
      key: 'apartmentId',
      render: () => {
        return (
          <el-select
            v-model={areaInfo.apartmentId}
            placeholder="请选择公寓"
            clearable
            onChange={apartmentChangeCallback}
            onClear={apartmentClearCallback}
          >
            {areaInfo.apartmentList.map((item) => (
              <el-option key={item.id} label={item.name} value={item.id}></el-option>
            ))}
          </el-select>
        )
      },
    },
  },
  { prop: 'apartmentName', label: '公寓' },
  { prop: 'roomNumber', label: '房间号' },
  { prop: 'categoryName', label: '故障类别' },
  {
    prop: 'preferredVisitTime',
    label: '期望上门',
    width: 170,
    render: ({ row }: { row: RepairOrderInterface }) =>
      formatTime(row.preferredVisitTime),
  },
  {
    prop: 'scheduledTime',
    label: '预约上门',
    width: 170,
    render: ({ row }: { row: RepairOrderInterface }) =>
      formatTime(row.scheduledTime),
  },
  {
    prop: 'status',
    label: '状态',
    tag: true,
    enum: getRepairStatusEnum,
    search: {
      el: 'select',
      props: { placeholder: '请选择状态', clearable: true },
    },
  },
  { prop: 'createTime', label: '创建时间', width: 170 },
  { prop: 'operation', label: '操作', fixed: 'right', width: 180 },
]

// *查询参数
const initParam = reactive<Partial<RepairOrderListQueryInterface>>({})

// 处理返回的数据格式
const dataCallback = (data: any) => {
  return {
    list: data?.records,
    total: data?.total,
  }
}

// 状态标签颜色
const getStatusTagType = (value: number | string) => {
  const status = Number(value)
  if (status === RepairStatus.WAIT_AUDIT) return 'warning'
  if (status === RepairStatus.REJECTED) return 'danger'
  if (status === RepairStatus.WAIT_SCHEDULE) return 'info'
  if (status === RepairStatus.SCHEDULED) return 'primary'
  if (status === RepairStatus.WAIT_ACCEPTANCE) return 'warning'
  if (status === RepairStatus.COMPLETED) return 'success'
  return 'info'
}

// 格式化时间
const formatTime = (time?: string) => {
  if (!time) return '—'
  return dayjs(time).format('YYYY-MM-DD HH:mm')
}

// 详情弹窗
const openDetail = async (row: RepairOrderInterface) => {
  try {
    const { data } = await getRepairDetail(row.id)
    detailInfo.value = data
    detailDialogVisible.value = true
  } catch (error) {
    console.log(error)
  }
}

// 审核弹窗
const openAudit = (row: RepairOrderInterface) => {
  auditForm.id = row.id
  auditForm.approved = true
  auditForm.auditRemark = ''
  auditDialogVisible.value = true
}

// 审核提交
const auditHandle = async () => {
  if (!auditForm.approved && !auditForm.auditRemark) {
    ElMessage.warning('驳回时请填写原因')
    return
  }
  try {
    await auditRepairOrder(auditForm)
    ElMessage.success('审核成功')
    auditDialogVisible.value = false
    proTable.value?.getTableList()
  } catch (error) {
    console.log(error)
  }
}

// 预约弹窗
const openSchedule = (row: RepairOrderInterface) => {
  scheduleForm.id = row.id
  scheduleForm.scheduledTime = ''
  scheduleForm.maintainerName = ''
  scheduleForm.maintainerPhone = ''
  scheduleDialogVisible.value = true
}

// 预约提交
const scheduleHandle = async () => {
  if (!scheduleForm.scheduledTime) {
    ElMessage.warning('请选择预约时间')
    return
  }
  if (!scheduleForm.maintainerName || !scheduleForm.maintainerPhone) {
    ElMessage.warning('请填写维修人员信息')
    return
  }
  try {
    await scheduleRepairOrder(scheduleForm)
    ElMessage.success('预约成功')
    scheduleDialogVisible.value = false
    proTable.value?.getTableList()
  } catch (error) {
    console.log(error)
  }
}

// 标记完工
const finishHandle = async (row: RepairOrderInterface) => {
  try {
    await ElMessageBox.confirm('确认已完成维修并通知租客验收？', '提示', {
      confirmButtonText: '确认',
      cancelButtonText: '取消',
      type: 'warning',
    })
    await finishRepairOrder(row.id)
    ElMessage.success('操作成功')
    proTable.value?.getTableList()
  } catch (error) {
    console.log(error)
  }
}

//#region <省市区查询相关>
async function getProvinceListHandle() {
  try {
    const { data } = await getProvinceList()
    areaInfo.provinceList = data
    proTable.value?.enumMap.set('provinceId', areaInfo.provinceList)
  } catch (error) {
    console.log(error)
  }
}
async function getCityListHandle(provinceId: number) {
  try {
    const { data } = await getCityList(provinceId)
    areaInfo.cityList = data
    proTable.value?.enumMap.set('cityId', areaInfo.cityList)
  } catch (error) {
    console.log(error)
  }
}
async function getDistrictListHandle(cityId: number) {
  try {
    const { data } = await getDistrictList(cityId)
    areaInfo.districtList = data
    proTable.value?.enumMap.set('districtId', areaInfo.districtList)
  } catch (error) {
    console.log(error)
  }
}
async function getApartmentListHandle(districtId: number) {
  try {
    const { data } = await getApartmentListByDistrictId(districtId)
    areaInfo.apartmentList = data
    proTable.value?.enumMap.set('apartmentId', areaInfo.apartmentList)
  } catch (error) {
    console.log(error)
  }
}
function resetCity() {
  areaInfo.cityId = ''
  areaInfo.cityList = []
  proTable.value?.enumMap.set('cityId', [])
  proTable.value!.searchParam.cityId = ''
}
function resetDistrict() {
  areaInfo.districtId = ''
  areaInfo.districtList = []
  proTable.value?.enumMap.set('districtId', [])
  proTable.value!.searchParam.districtId = ''
}
function resetApartment() {
  areaInfo.apartmentId = ''
  areaInfo.apartmentList = []
  proTable.value?.enumMap.set('apartmentId', [])
  proTable.value!.searchParam.apartmentId = ''
}
const provinceChangeCallback = async () => {
  let provinceId = proTable.value!.searchParam.provinceId
  if (provinceId) {
    resetCity()
    resetDistrict()
    resetApartment()
    await getCityListHandle(provinceId)
  }
}
const provinceClearCallback = () => {
  areaInfo.provinceId = ''
  proTable.value!.searchParam.provinceId = ''
  resetCity()
  resetDistrict()
  resetApartment()
}
const cityChangeCallback = async () => {
  let cityId = proTable.value!.searchParam.cityId
  if (cityId) {
    resetDistrict()
    resetApartment()
    await getDistrictListHandle(cityId)
  }
}
const cityClearCallback = () => {
  areaInfo.cityId = ''
  proTable.value!.searchParam.cityId = ''
  resetDistrict()
  resetApartment()
}
const districtChangeCallback = async () => {
  let districtId = proTable.value!.searchParam.districtId
  if (districtId) {
    resetApartment()
    await getApartmentListHandle(districtId)
  }
}
const districtClearCallback = () => {
  areaInfo.districtId = ''
  proTable.value!.searchParam.districtId = ''
  resetApartment()
}
const apartmentChangeCallback = async () => {
  // 无额外逻辑，仅占位
}
const apartmentClearCallback = () => {
  areaInfo.apartmentId = ''
  proTable.value!.searchParam.apartmentId = ''
}
//#endregion

onMounted(() => {
  getProvinceListHandle()
})
</script>

<style scoped lang="scss">
.detail-wrapper {
  display: flex;
  flex-direction: column;
  gap: 12px;

  .detail-row {
    display: flex;
    align-items: flex-start;
    gap: 12px;

    .label {
      width: 80px;
      color: #606266;
      font-size: 13px;
    }

    .value {
      color: #303133;
      font-size: 13px;
      flex: 1;
      line-height: 1.6;
    }
  }

  .image-grid {
    display: grid;
    grid-template-columns: repeat(auto-fill, minmax(88px, 1fr));
    gap: 8px;
  }
}
</style>
