<template>
  <el-card>
    <ProTable
      ref="proTable"
      :columns="columns"
      :requestApi="requestBillPage"
      :dataCallback="dataCallback"
      :stripe="true"
    >
      <template #tableHeader>
        <el-button type="primary" icon="Plus" @click="openAdd">新增账单</el-button>
      </template>
      <template #operation="scope">
        <el-button type="primary" icon="View" @click="openDetail(scope.row)">
          详情
        </el-button>
        <el-button
          v-if="scope.row.status === ORDER_STATUS.PENDING"
          type="warning"
          icon="Edit"
          @click="openEdit(scope.row)"
        >
          编辑
        </el-button>
      </template>
    </ProTable>

    <!-- 新增账单弹窗 -->
    <el-dialog v-model="addVisible" title="新增待支付账单" width="660px" destroy-on-close>
      <el-form ref="addFormRef" :model="addForm" :rules="addRules" label-width="110px">
        <el-form-item label="省份" prop="provinceId">
          <el-select
            v-model="addForm.provinceId"
            class="full-width"
            clearable
            filterable
            placeholder="请选择省份"
            @change="onProvinceChange"
          >
            <el-option
              v-for="item in provinceList"
              :key="item.id"
              :label="item.name"
              :value="item.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="城市" prop="cityId">
          <el-select
            v-model="addForm.cityId"
            class="full-width"
            clearable
            filterable
            placeholder="请选择城市"
            :disabled="!addForm.provinceId"
            @change="onCityChange"
          >
            <el-option
              v-for="item in cityList"
              :key="item.id"
              :label="item.name"
              :value="item.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="区县" prop="districtId">
          <el-select
            v-model="addForm.districtId"
            class="full-width"
            clearable
            filterable
            placeholder="请选择区县"
            :disabled="!addForm.cityId"
            @change="onDistrictChange"
          >
            <el-option
              v-for="item in districtList"
              :key="item.id"
              :label="item.name"
              :value="item.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="公寓" prop="apartmentId">
          <el-select
            v-model="addForm.apartmentId"
            class="full-width"
            clearable
            filterable
            placeholder="请选择公寓"
            :disabled="!addForm.districtId"
            @change="onApartmentChange"
          >
            <el-option
              v-for="item in apartmentList"
              :key="item.id"
              :label="item.name"
              :value="item.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="房间" prop="roomId">
          <el-select
            v-model="addForm.roomId"
            class="full-width"
            clearable
            filterable
            placeholder="请选择房间"
            :disabled="!addForm.apartmentId"
            @change="onRoomChange"
          >
            <el-option
              v-for="item in roomList"
              :key="item.id"
              :label="String(item.roomNumber)"
              :value="item.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="租客" prop="leaseAgreementId">
          <el-select
            v-model="addForm.leaseAgreementId"
            class="full-width"
            clearable
            filterable
            placeholder="请选择租客"
            :disabled="!addForm.roomId"
          >
            <el-option
              v-for="item in tenantOptions"
              :key="item.leaseAgreementId"
              :label="`${item.tenantName || '-'}（${item.tenantPhone || '-'}）- ${item.statusName || '-'}`"
              :value="item.leaseAgreementId"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="业务类型" prop="bizType">
          <el-select
            v-model="addForm.bizType"
            class="full-width"
            clearable
            placeholder="请选择业务类型"
          >
            <el-option
              v-for="item in billBizTypeOptions"
              :key="item.value"
              :label="item.label"
              :value="item.value"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="金额" prop="amount">
          <el-input-number
            v-model="addForm.amount"
            :min="0.01"
            :precision="2"
            controls-position="right"
            class="full-width"
          />
        </el-form-item>
        <el-form-item label="账单周期">
          <el-date-picker
            v-model="addForm.periodRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            value-format="YYYY-MM-DD"
            class="full-width"
          />
        </el-form-item>
        <el-form-item label="备注">
          <el-input
            v-model="addForm.remark"
            type="textarea"
            :rows="3"
            maxlength="200"
            show-word-limit
            placeholder="可填写备注"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="addVisible = false">取消</el-button>
        <el-button type="primary" :loading="addSubmitting" @click="submitAdd">
          创建
        </el-button>
      </template>
    </el-dialog>

    <!-- 详情弹窗 -->
    <el-dialog v-model="detailVisible" title="账单详情" width="760px">
      <el-skeleton v-if="detailLoading" :rows="7" animated />
      <el-descriptions v-else-if="detailData" :column="1" border>
        <el-descriptions-item label="订单号">
          {{ detailData.orderNo || '-' }}
        </el-descriptions-item>
        <el-descriptions-item label="租客">
          {{ `${detailData.userNickname || '-'}（${detailData.userPhone || '-'}）` }}
        </el-descriptions-item>
        <el-descriptions-item label="业务类型">
          {{ getBizTypeLabel(detailData.bizType) || '-' }}
        </el-descriptions-item>
        <el-descriptions-item label="状态">
          {{ getStatusLabel(detailData.status) || '-' }}
        </el-descriptions-item>
        <el-descriptions-item label="金额">
          {{ detailData.amount }}
        </el-descriptions-item>
        <el-descriptions-item label="账单周期">
          {{ formatPeriod(detailData.periodStartDate, detailData.periodEndDate) }}
        </el-descriptions-item>
        <el-descriptions-item label="公寓/房间">
          {{ `${detailData.apartmentName || '-'} / ${detailData.roomNumber || '-'}` }}
        </el-descriptions-item>
        <el-descriptions-item label="租约ID">
          {{ detailData.leaseAgreementId || '-' }}
        </el-descriptions-item>
        <el-descriptions-item label="支付渠道">
          {{ getPayChannelLabel(detailData.payChannel) || '-' }}
        </el-descriptions-item>
        <el-descriptions-item label="支付时间">
          {{ detailData.payTime || '-' }}
        </el-descriptions-item>
        <el-descriptions-item label="支付流水号">
          {{ detailData.mockTradeNo || '-' }}
        </el-descriptions-item>
        <el-descriptions-item label="备注">
          {{ detailData.remark || '-' }}
        </el-descriptions-item>
        <el-descriptions-item label="创建时间">
          {{ detailData.createTime || '-' }}
        </el-descriptions-item>
      </el-descriptions>
    </el-dialog>

    <!-- 编辑弹窗（仅待支付账单可编辑） -->
    <el-dialog v-model="editVisible" title="编辑待支付账单" width="520px">
      <el-form ref="editFormRef" :model="editForm" label-width="100px">
        <el-form-item label="金额" required>
          <el-input-number
            v-model="editForm.amount"
            :min="0.01"
            :precision="2"
            controls-position="right"
            class="full-width"
          />
        </el-form-item>
        <el-form-item label="账单周期">
          <el-date-picker
            v-model="editForm.periodRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            value-format="YYYY-MM-DD"
            class="full-width"
          />
        </el-form-item>
        <el-form-item label="备注">
          <el-input
            v-model="editForm.remark"
            type="textarea"
            :rows="3"
            maxlength="200"
            show-word-limit
            placeholder="可填写备注"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="editVisible = false">取消</el-button>
        <el-button type="primary" :loading="editLoading" @click="submitEdit">
          保存
        </el-button>
      </template>
    </el-dialog>
  </el-card>
</template>

<script setup lang="tsx">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, FormInstance, FormRules } from 'element-plus'
import { ColumnProps } from '@/components/ProTable/src/types'
import ProTable from '@/components/ProTable/src/ProTable.vue'
import {
  createPendingBill,
  getBillDetail,
  getBillPage,
  getBillTenantOptionsByRoomId,
  getPayBizTypeOptions,
  getPayChannelOptions,
  getPayOrderStatusOptions,
  updatePendingBill,
} from '@/api/billManagement'
import type {
  BillCreateRequest,
  BillDetail,
  BillItem,
  BillTenantOption,
  EnumOption,
} from '@/api/billManagement/types'
import {
  getApartmentListByDistrictId,
  getCityList,
  getDistrictList,
  getProvinceList,
} from '@/api/apartmentManagement'
import type {
  ApartmentInterface,
  RegionInterface,
} from '@/api/apartmentManagement/types'
import { getRoomListByApartmentId } from '@/api/rentManagement'
import type { RoomInfoInterface } from '@/api/rentManagement/types'

const ALLOWED_CREATE_BIZ_TYPE = [3, 4, 5]

// 订单状态值（用于权限控制，label 仍来自后端枚举）
const ORDER_STATUS = {
  PENDING: 1,
  PAID: 2,
  CLOSED: 3,
}

const proTable = ref<InstanceType<typeof ProTable>>()
const detailVisible = ref(false)
const detailLoading = ref(false)
const detailData = ref<BillDetail | null>(null)
const editVisible = ref(false)
const editLoading = ref(false)
const addVisible = ref(false)
const addSubmitting = ref(false)

const editFormRef = ref()
const addFormRef = ref<FormInstance>()
const editForm = ref({
  id: 0,
  amount: 0,
  periodRange: [] as string[],
  remark: '',
})
const addForm = reactive({
  provinceId: '' as number | string | '',
  cityId: '' as number | string | '',
  districtId: '' as number | string | '',
  apartmentId: '' as number | string | '',
  roomId: '' as number | string | '',
  leaseAgreementId: '' as number | string | '',
  bizType: undefined as number | undefined,
  amount: undefined as number | undefined,
  periodRange: [] as string[],
  remark: '',
})

const addRules: FormRules = {
  provinceId: [{ required: true, message: '请选择省份', trigger: 'change' }],
  cityId: [{ required: true, message: '请选择城市', trigger: 'change' }],
  districtId: [{ required: true, message: '请选择区县', trigger: 'change' }],
  apartmentId: [{ required: true, message: '请选择公寓', trigger: 'change' }],
  roomId: [{ required: true, message: '请选择房间', trigger: 'change' }],
  leaseAgreementId: [{ required: true, message: '请选择租客', trigger: 'change' }],
  bizType: [{ required: true, message: '请选择业务类型', trigger: 'change' }],
  amount: [{ required: true, message: '请输入账单金额', trigger: 'blur' }],
}

const provinceList = ref<RegionInterface[]>([])
const cityList = ref<RegionInterface[]>([])
const districtList = ref<RegionInterface[]>([])
const apartmentList = ref<ApartmentInterface[]>([])
const roomList = ref<RoomInfoInterface[]>([])
const tenantOptions = ref<BillTenantOption[]>([])
const billBizTypeOptions = ref<EnumOption[]>([])

// 枚举 label 映射（用于详情展示，避免硬编码文本）
const bizTypeMap = ref<Record<number, string>>({})
const statusMap = ref<Record<number, string>>({})
const payChannelMap = ref<Record<number, string>>({})

const columns: ColumnProps<BillItem>[] = [
  {
    prop: 'orderNo',
    label: '订单号',
    search: { el: 'input', props: { placeholder: '请输入订单号' } },
    minWidth: 180,
  },
  {
    prop: 'userNickname',
    label: '租客昵称',
    search: { el: 'input', props: { placeholder: '请输入昵称' } },
    minWidth: 120,
  },
  {
    prop: 'userPhone',
    label: '租客手机号',
    search: { el: 'input', props: { placeholder: '请输入手机号' } },
    minWidth: 120,
  },
  {
    prop: 'bizType',
    label: '业务类型',
    enum: getPayBizTypeOptions,
    isFilterEnum: true,
    search: { el: 'select', props: { placeholder: '请选择类型' } },
    minWidth: 120,
  },
  {
    prop: 'status',
    label: '状态',
    enum: getPayOrderStatusOptions,
    isFilterEnum: true,
    search: { el: 'select', props: { placeholder: '请选择状态' } },
    minWidth: 100,
  },
  {
    prop: 'amount',
    label: '金额',
    minWidth: 100,
  },
  {
    prop: 'payChannel',
    label: '支付渠道',
    enum: getPayChannelOptions,
    isFilterEnum: true,
    search: { el: 'select', props: { placeholder: '请选择渠道' } },
    minWidth: 120,
  },
  {
    prop: 'leaseAgreementId',
    label: '租约ID',
    search: { el: 'input', props: { placeholder: '请输入租约ID' } },
    minWidth: 120,
  },
  {
    prop: 'apartmentName',
    label: '公寓',
    minWidth: 140,
  },
  {
    prop: 'roomNumber',
    label: '房间号',
    search: { el: 'input', props: { placeholder: '请输入房间号' } },
    minWidth: 100,
  },
  {
    prop: 'periodStartDate',
    label: '账单开始',
    minWidth: 120,
  },
  {
    prop: 'periodEndDate',
    label: '账单结束',
    minWidth: 120,
  },
  {
    prop: 'createTime',
    label: '创建时间',
    minWidth: 160,
    search: {
      el: 'date-picker',
      key: 'createTimeRange',
      props: {
        type: 'daterange',
        valueFormat: 'YYYY-MM-DD HH:mm:ss',
      },
    },
  },
  {
    prop: 'payTime',
    label: '支付时间',
    minWidth: 160,
  },
  {
    prop: 'remark',
    label: '备注',
    minWidth: 160,
  },
  { prop: 'operation', label: '操作', fixed: 'right', width: 200 },
]

// 列表请求：将时间范围转换为 startTime/endTime
const requestBillPage = (params: any) => {
  const { createTimeRange, ...rest } = params
  const [startTime, endTime] = createTimeRange || []
  return getBillPage({
    ...rest,
    startTime,
    endTime,
  })
}

// ProTable 数据回调
const dataCallback = (data: any) => {
  return {
    list: data?.records,
    total: data?.total,
  }
}

const resetCity = () => {
  addForm.cityId = ''
  cityList.value = []
}

const resetDistrict = () => {
  addForm.districtId = ''
  districtList.value = []
}

const resetApartment = () => {
  addForm.apartmentId = ''
  apartmentList.value = []
}

const resetRoom = () => {
  addForm.roomId = ''
  roomList.value = []
}

const resetTenant = () => {
  addForm.leaseAgreementId = ''
  tenantOptions.value = []
}

const resetAddForm = () => {
  addForm.provinceId = ''
  addForm.cityId = ''
  addForm.districtId = ''
  addForm.apartmentId = ''
  addForm.roomId = ''
  addForm.leaseAgreementId = ''
  addForm.bizType = undefined
  addForm.amount = undefined
  addForm.periodRange = []
  addForm.remark = ''
  provinceList.value = []
  cityList.value = []
  districtList.value = []
  apartmentList.value = []
  roomList.value = []
  tenantOptions.value = []
}

const openAdd = async () => {
  addVisible.value = true
  resetAddForm()
  addFormRef.value?.clearValidate()
  if (!billBizTypeOptions.value.length) {
    await loadEnumOptions()
  }
  await loadProvinceList()
}

const loadProvinceList = async () => {
  try {
    const { data } = await getProvinceList()
    provinceList.value = data || []
  } catch (error) {
    provinceList.value = []
  }
}

const onProvinceChange = async (provinceId: number | string) => {
  resetCity()
  resetDistrict()
  resetApartment()
  resetRoom()
  resetTenant()
  if (!provinceId) return
  try {
    const { data } = await getCityList(provinceId)
    cityList.value = data || []
  } catch (error) {
    cityList.value = []
  }
}

const onCityChange = async (cityId: number | string) => {
  resetDistrict()
  resetApartment()
  resetRoom()
  resetTenant()
  if (!cityId) return
  try {
    const { data } = await getDistrictList(cityId)
    districtList.value = data || []
  } catch (error) {
    districtList.value = []
  }
}

const onDistrictChange = async (districtId: number | string) => {
  resetApartment()
  resetRoom()
  resetTenant()
  if (!districtId) return
  try {
    const { data } = await getApartmentListByDistrictId(districtId)
    apartmentList.value = data || []
  } catch (error) {
    apartmentList.value = []
  }
}

const onApartmentChange = async (apartmentId: number | string) => {
  resetRoom()
  resetTenant()
  if (!apartmentId) return
  try {
    const { data } = await getRoomListByApartmentId(apartmentId)
    roomList.value = data || []
  } catch (error) {
    roomList.value = []
  }
}

const onRoomChange = async (roomId: number | string) => {
  resetTenant()
  if (!roomId) return
  try {
    const { data } = await getBillTenantOptionsByRoomId(roomId)
    tenantOptions.value = data || []
  } catch (error) {
    tenantOptions.value = []
  }
}

const submitAdd = async () => {
  try {
    await addFormRef.value?.validate()
  } catch (error) {
    return
  }

  const [periodStartDate, periodEndDate] = addForm.periodRange || []
  if ((periodStartDate && !periodEndDate) || (!periodStartDate && periodEndDate)) {
    ElMessage.warning('账单周期开始与结束时间必须同时填写')
    return
  }
  if (periodStartDate && periodEndDate && periodStartDate >= periodEndDate) {
    ElMessage.warning('账单周期结束时间必须晚于开始时间')
    return
  }

  const selectedTenant = tenantOptions.value.find(
    (item) => String(item.leaseAgreementId) === String(addForm.leaseAgreementId),
  )
  if (!selectedTenant?.userId) {
    ElMessage.warning('请选择有效租客')
    return
  }
  if (!addForm.amount || addForm.amount <= 0) {
    ElMessage.warning('账单金额必须大于 0')
    return
  }

  const payload: BillCreateRequest = {
    apartmentId: addForm.apartmentId,
    roomId: addForm.roomId,
    leaseAgreementId: addForm.leaseAgreementId,
    userId: selectedTenant.userId,
    bizType: Number(addForm.bizType),
    amount: Number(addForm.amount),
    periodStartDate,
    periodEndDate,
    remark: addForm.remark?.trim() || undefined,
  }

  addSubmitting.value = true
  try {
    await createPendingBill(payload)
    ElMessage.success('新增成功')
    addVisible.value = false
    proTable.value?.getTableList()
  } finally {
    addSubmitting.value = false
  }
}

// 打开详情
const openDetail = async (row: BillItem) => {
  detailVisible.value = true
  detailLoading.value = true
  detailData.value = null
  try {
    const res = await getBillDetail(row.id)
    detailData.value = res.data
  } finally {
    detailLoading.value = false
  }
}

// 打开编辑弹窗
const openEdit = async (row: BillItem) => {
  if (row.status !== ORDER_STATUS.PENDING) {
    ElMessage.warning('仅允许编辑待支付账单')
    return
  }
  editVisible.value = true
  editLoading.value = true
  try {
    const res = await getBillDetail(row.id)
    const detail = res.data
    editForm.value.id = detail.id
    editForm.value.amount = detail.amount
    editForm.value.remark = detail.remark || ''
    editForm.value.periodRange = detail.periodStartDate && detail.periodEndDate
      ? [detail.periodStartDate, detail.periodEndDate]
      : []
  } finally {
    editLoading.value = false
  }
}

// 提交编辑
const submitEdit = async () => {
  if (!editForm.value.amount || editForm.value.amount <= 0) {
    ElMessage.warning('账单金额必须大于 0')
    return
  }
  const range = editForm.value.periodRange || []
  const periodStartDate = range[0]
  const periodEndDate = range[1]
  if ((periodStartDate && !periodEndDate) || (!periodStartDate && periodEndDate)) {
    ElMessage.warning('账单周期开始与结束时间必须同时填写')
    return
  }
  if (periodStartDate && periodEndDate && periodStartDate >= periodEndDate) {
    ElMessage.warning('账单周期结束时间必须晚于开始时间')
    return
  }

  editLoading.value = true
  try {
    await updatePendingBill({
      id: editForm.value.id,
      amount: editForm.value.amount,
      periodStartDate,
      periodEndDate,
      remark: editForm.value.remark?.trim() ?? '',
    })
    ElMessage.success('更新成功')
    editVisible.value = false
    proTable.value?.getTableList()
  } finally {
    editLoading.value = false
  }
}

const isAllowedCreateBizType = (value: number) =>
  ALLOWED_CREATE_BIZ_TYPE.includes(value)

// 加载枚举并构建 label 映射
const loadEnumOptions = async () => {
  try {
    const res = await getPayBizTypeOptions()
    const map: Record<number, string> = {}
    const createList: EnumOption[] = []
    ;(res.data || []).forEach((item) => {
      map[item.value] = item.label
      if (isAllowedCreateBizType(item.value)) {
        createList.push(item)
      }
    })
    bizTypeMap.value = map
    billBizTypeOptions.value = createList
  } catch (error) {
    bizTypeMap.value = {}
    billBizTypeOptions.value = []
  }

  try {
    const res = await getPayOrderStatusOptions()
    const map: Record<number, string> = {}
    ;(res.data || []).forEach((item) => {
      map[item.value] = item.label
    })
    statusMap.value = map
  } catch (error) {
    statusMap.value = {}
  }

  try {
    const res = await getPayChannelOptions()
    const map: Record<number, string> = {}
    ;(res.data || []).forEach((item) => {
      map[item.value] = item.label
    })
    payChannelMap.value = map
  } catch (error) {
    payChannelMap.value = {}
  }
}

const getBizTypeLabel = (value?: number) => {
  if (value === null || value === undefined) return ''
  return bizTypeMap.value[value]
}

const getStatusLabel = (value?: number) => {
  if (value === null || value === undefined) return ''
  return statusMap.value[value]
}

const getPayChannelLabel = (value?: number) => {
  if (value === null || value === undefined) return ''
  return payChannelMap.value[value]
}

const formatPeriod = (start?: string, end?: string) => {
  if (!start && !end) return '-'
  return `${start || '-'} 至 ${end || '-'}`
}

onMounted(() => {
  loadEnumOptions()
})
</script>

<style scoped lang="scss">
.full-width {
  width: 100%;
}
</style>
