<template>
  <el-card>
    <ProTable
      ref="proTable"
      :dataCallback="dataCallback"
      :columns="columns"
      :requestApi="getRoomVectorPage"
      :initParam="initParam"
      :stripe="true"
      row-key="roomId"
    >
      <template #tableHeader>
        <el-button type="primary" icon="Refresh" @click="rebuildAllHandle">
          重建全部
        </el-button>
        <el-button type="danger" icon="Delete" @click="removeAllHandle">
          删除全部
        </el-button>
      </template>
      <!-- 表格操作 -->
      <template #operation="scope">
        <el-button
          type="primary"
          link
          icon="Refresh"
          @click="rebuildHandle(scope.row)"
        >
          重建
        </el-button>
        <el-button
          type="danger"
          link
          icon="Delete"
          @click="removeHandle(scope.row)"
        >
          删除向量
        </el-button>
      </template>
    </ProTable>
  </el-card>
</template>

<script setup lang="tsx">
import { onMounted, reactive, ref } from 'vue'
import { ColumnProps } from '@/components/ProTable/src/types'
import ProTable from '@/components/ProTable/src/ProTable.vue'
import { useHandleData } from '@/hooks/useHandleData'
import {
  getRoomVectorPage,
  getVectorStatusOptions,
  rebuildAllRoomVectors,
  rebuildRoomVectorById,
  removeRoomVectorById,
  removeAllRoomVectors,
} from '@/api/vectorManagement'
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
import { RoomVectorItem } from '@/api/vectorManagement/types'

// *获取 ProTable 元素，调用其刷新数据方法
const proTable = ref<InstanceType<typeof ProTable>>()

// 地区数据（用于筛选）
const areaInfo = reactive({
  // 省份数据
  provinceList: [] as RegionInterface[],
  provinceId: '',
  // 市区数据
  cityList: [] as RegionInterface[],
  cityId: '',
  // 区县数据
  districtList: [] as RegionInterface[],
  districtId: '',
  // 公寓数据
  apartmentList: [] as ApartmentInterface[],
  apartmentId: '',
})

/**
 * 向量状态枚举（带 Tag 类型），避免前端硬编码显示文本
 */
const getVectorStatusEnum = async () => {
  const { data } = await getVectorStatusOptions()
  return {
    data: data.map((item) => ({
      ...item,
      tagType: getStatusTagType(item.value),
    })),
  }
}

/**
 * 根据状态值返回 Tag 类型（只做颜色映射）
 */
function getStatusTagType(value: number | string) {
  const status = Number(value)
  if (status === 1) return 'warning'
  if (status === 2) return 'success'
  if (status === 3) return 'danger'
  return 'info'
}

/**
 * 格式化时间
 */
function formatTime(value: string | undefined) {
  if (!value) return ''
  const date = new Date(value)
  const y = date.getFullYear()
  const m = (date.getMonth() + 1).toString().padStart(2, '0')
  const d = date.getDate().toString().padStart(2, '0')
  const h = date.getHours().toString().padStart(2, '0')
  const min = date.getMinutes().toString().padStart(2, '0')
  const s = date.getSeconds().toString().padStart(2, '0')
  return `${y}-${m}-${d} ${h}:${min}:${s}`
}

// *表格配置项
const columns: ColumnProps[] = [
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
              <el-option
                key={item.id}
                label={item.name}
                value={item.id}
              ></el-option>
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
              <el-option
                key={item.id}
                label={item.name}
                value={item.id}
              ></el-option>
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
              <el-option
                key={item.id}
                label={item.name}
                value={item.id}
              ></el-option>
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
              <el-option
                key={item.id}
                label={item.name}
                value={item.id}
              ></el-option>
            ))}
          </el-select>
        )
      },
    },
  },
  {
    prop: 'roomNumber',
    label: '房间号',
    search: {
      el: 'input',
      props: { placeholder: '请输入房间号' },
    },
  },
  { prop: 'rent', label: '租金（元/月）' },
  { prop: 'apartmentName', label: '公寓' },
  { prop: 'provinceName', label: '省份' },
  { prop: 'cityName', label: '城市' },
  { prop: 'districtName', label: '区域' },
  {
    prop: 'status',
    label: '索引状态',
    tag: true,
    enum: getVectorStatusEnum,
    search: {
      el: 'select',
      props: { placeholder: '请选择索引状态', clearable: true },
    },
  },
  {
    prop: 'lastIndexTime',
    label: '最后索引时间',
    width: 170,
    render: ({ row }: { row: RoomVectorItem }) => {
      return formatTime(row.lastIndexTime)
    },
  },
  { prop: 'chunkCount', label: '分片数', width: 80 },
  { prop: 'lastError', label: '最近错误' },
  { prop: 'operation', label: '操作', fixed: 'right', width: 200 },
]

// *查询参数
const initParam = reactive({})

// 处理返回的数据格式
const dataCallback = (data: any) => {
  return {
    list: data?.records,
    total: data?.total,
  }
}

//#region <省市区查询相关>
// 获取省份
async function getProvinceListHandle() {
  try {
    const { data } = await getProvinceList()
    areaInfo.provinceList = data
    proTable.value?.enumMap.set('provinceId', areaInfo.provinceList)
  } catch (error) {
    console.log(error)
  }
}
// 获取城市
async function getCityListHandle(provinceId: number) {
  try {
    const { data } = await getCityList(provinceId)
    areaInfo.cityList = data
    proTable.value?.enumMap.set('cityId', areaInfo.cityList)
  } catch (error) {
    console.log(error)
  }
}
// 获取区域
async function getDistrictListHandle(cityId: number) {
  try {
    const { data } = await getDistrictList(cityId)
    areaInfo.districtList = data
    proTable.value?.enumMap.set('districtId', areaInfo.districtList)
  } catch (error) {
    console.log(error)
  }
}
// 获取公寓
async function getApartmentListHandle(districtId: number) {
  try {
    const { data } = await getApartmentListByDistrictId(districtId)
    areaInfo.apartmentList = data
    proTable.value?.enumMap.set('apartmentId', areaInfo.apartmentList)
  } catch (error) {
    console.log(error)
  }
}
// 重置市数据
function resetCity() {
  areaInfo.cityId = ''
  areaInfo.cityList = []
  proTable.value?.enumMap.set('cityId', [])
  proTable.value!.searchParam.cityId = ''
}
// 重置区数据
function resetDistrict() {
  areaInfo.districtId = ''
  areaInfo.districtList = []
  proTable.value?.enumMap.set('districtId', [])
  proTable.value!.searchParam.districtId = ''
}
// 重置公寓数据
function resetApartment() {
  areaInfo.apartmentId = ''
  areaInfo.apartmentList = []
  proTable.value?.enumMap.set('apartmentId', [])
  proTable.value!.searchParam.apartmentId = ''
}
// 省份改变回调
const provinceChangeCallback = async () => {
  let provinceId = proTable.value!.searchParam.provinceId
  if (provinceId) {
    resetCity()
    resetDistrict()
    resetApartment()
    await getCityListHandle(provinceId)
  }
}
// 省份清除回调
const provinceClearCallback = () => {
  areaInfo.provinceId = ''
  proTable.value!.searchParam.provinceId = ''
  resetCity()
  resetDistrict()
  resetApartment()
}
// 城市改变回调
const cityChangeCallback = async () => {
  let cityId = proTable.value!.searchParam.cityId
  if (cityId) {
    resetDistrict()
    resetApartment()
    await getDistrictListHandle(cityId)
  }
}
// 城市清除回调
const cityClearCallback = () => {
  areaInfo.cityId = ''
  proTable.value!.searchParam.cityId = ''
  resetDistrict()
  resetApartment()
}
// 区域改变回调
const districtChangeCallback = async () => {
  let districtId = proTable.value!.searchParam.districtId
  if (districtId) {
    resetApartment()
    await getApartmentListHandle(districtId)
  }
}
// 区域清除回调
const districtClearCallback = () => {
  areaInfo.districtId = ''
  proTable.value!.searchParam.districtId = ''
  resetApartment()
}
// 公寓改变回调
const apartmentChangeCallback = async () => {}
// 公寓清除回调
const apartmentClearCallback = () => {
  areaInfo.apartmentId = ''
  proTable.value!.searchParam.apartmentId = ''
}
//#endregion

/**
 * 重建单个房间向量
 */
const rebuildHandle = async (row: RoomVectorItem) => {
  await useHandleData(
    rebuildRoomVectorById as any,
    row.roomId,
    `重建${row.apartmentName}${row.roomNumber}向量`,
  )
  proTable.value?.getTableList()
}

/**
 * 删除单个房间向量
 */
const removeHandle = async (row: RoomVectorItem) => {
  await useHandleData(
    removeRoomVectorById as any,
    row.roomId,
    `删除${row.apartmentName}${row.roomNumber}向量`,
  )
  proTable.value?.getTableList()
}

/**
 * 重建全部房间向量
 */
const rebuildAllHandle = async () => {
  await useHandleData(
    rebuildAllRoomVectors as any,
    undefined as any,
    '重建全部房间向量',
  )
  proTable.value?.getTableList()
}

/**
 * 删除全部房间向量
 */
const removeAllHandle = async () => {
  await useHandleData(
    removeAllRoomVectors as any,
    undefined as any,
    '删除全部房间向量',
    'error',
  )
  proTable.value?.getTableList()
}

onMounted(() => {
  // 初始化省份筛选
  getProvinceListHandle()
})
</script>
