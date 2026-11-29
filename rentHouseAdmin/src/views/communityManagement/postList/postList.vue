<template>
  <el-card>
    <ProTable
      ref="proTable"
      :columns="columns"
      :requestApi="requestPostPage"
      :dataCallback="dataCallback"
      :stripe="true"
    >
      <template #operation="scope">
        <el-button type="primary" icon="View" @click="openDetail(scope.row)">
          详情
        </el-button>
        <el-button
          v-if="scope.row.status === POST_STATUS.NORMAL"
          type="danger"
          icon="CircleClose"
          @click="updateStatus(scope.row, POST_STATUS.BANNED)"
        >
          封禁
        </el-button>
        <el-button
          v-else
          type="success"
          icon="CircleCheck"
          @click="updateStatus(scope.row, POST_STATUS.NORMAL)"
        >
          启用
        </el-button>
      </template>
    </ProTable>

    <el-dialog v-model="detailVisible" title="帖子详情" width="720px">
      <el-skeleton v-if="detailLoading" :rows="6" animated />
      <el-descriptions v-else-if="detailData" :column="1" border>
        <el-descriptions-item label="标题">
          {{ detailData.title || '-' }}
        </el-descriptions-item>
        <el-descriptions-item label="作者">
          {{ detailData.userNickname || '-' }}
        </el-descriptions-item>
        <el-descriptions-item label="状态">
          {{ getStatusLabel(detailData.status) || '-' }}
        </el-descriptions-item>
        <el-descriptions-item label="创建时间">
          {{ detailData.createTime || '-' }}
        </el-descriptions-item>
        <el-descriptions-item label="内容">
          <div class="post-content">{{ detailData.content || '-' }}</div>
        </el-descriptions-item>
        <el-descriptions-item label="图片">
          <div v-if="detailData.imageUrls?.length" class="image-list">
            <el-image
              v-for="(img, idx) in detailData.imageUrls"
              :key="idx"
              :src="img"
              :preview-src-list="detailData.imageUrls"
              fit="cover"
              class="post-image"
            />
          </div>
          <span v-else>-</span>
        </el-descriptions-item>
        <el-descriptions-item label="互动数据">
          <div class="post-metrics">
            <span>点赞 {{ detailData.likeCount }}</span>
            <span>评论 {{ detailData.commentCount }}</span>
            <span>浏览 {{ detailData.viewCount }}</span>
          </div>
        </el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </el-card>
</template>

<script setup lang="tsx">
import { onMounted, ref } from 'vue'
import { ColumnProps } from '@/components/ProTable/src/types'
import ProTable from '@/components/ProTable/src/ProTable.vue'
import { useHandleData } from '@/hooks/useHandleData'
import {
  getCommunityPostDetail,
  getCommunityPostPage,
  getCommunityPostStatusOptions,
  updateCommunityPostStatus,
} from '@/api/communityManagement'
import type {
  CommunityPostDetail,
  CommunityPostItem,
} from '@/api/communityManagement/types'

const POST_STATUS = {
  NORMAL: 0,
  BANNED: 2,
}

const proTable = ref<InstanceType<typeof ProTable>>()
const detailVisible = ref(false)
const detailLoading = ref(false)
const detailData = ref<CommunityPostDetail | null>(null)
const statusLabelMap = ref<Record<number, string>>({})

const columns: ColumnProps<CommunityPostItem>[] = [
  {
    prop: 'title',
    label: '标题',
    search: { el: 'input', props: { placeholder: '请输入标题' } },
    minWidth: 160,
  },
  {
    prop: 'userNickname',
    label: '作者',
    search: { el: 'input', props: { placeholder: '请输入作者昵称' } },
    minWidth: 120,
  },
  {
    prop: 'status',
    label: '状态',
    enum: getCommunityPostStatusOptions,
    isFilterEnum: true,
    search: { el: 'select', props: { placeholder: '请选择状态' } },
    minWidth: 100,
  },
  {
    prop: 'likeCount',
    label: '点赞',
    width: 80,
  },
  {
    prop: 'commentCount',
    label: '评论',
    width: 80,
  },
  {
    prop: 'viewCount',
    label: '浏览',
    width: 80,
  },
  {
    prop: 'createTime',
    label: '发布时间',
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
  { prop: 'operation', label: '操作', fixed: 'right', width: 220 },
]

const requestPostPage = (params: any) => {
  const { createTimeRange, ...rest } = params
  const [startTime, endTime] = createTimeRange || []
  return getCommunityPostPage({
    ...rest,
    startTime,
    endTime,
  })
}

const dataCallback = (data: any) => {
  return {
    list: data?.records,
    total: data?.total,
  }
}

const openDetail = async (row: CommunityPostItem) => {
  detailVisible.value = true
  detailLoading.value = true
  detailData.value = null
  try {
    const res = await getCommunityPostDetail(row.id)
    detailData.value = res.data
  } finally {
    detailLoading.value = false
  }
}

const updateStatus = async (row: CommunityPostItem, status: number) => {
  const actionText = status === POST_STATUS.BANNED ? '封禁' : '启用'
  await useHandleData(
    updateCommunityPostStatus,
    { postId: row.id, status },
    actionText,
  )
  proTable.value?.getTableList()
}

const loadStatusOptions = async () => {
  try {
    const res = await getCommunityPostStatusOptions()
    const map: Record<number, string> = {}
    ;(res.data || []).forEach((item) => {
      map[item.value] = item.label
    })
    statusLabelMap.value = map
  } catch (error) {
    statusLabelMap.value = {}
  }
}

const getStatusLabel = (status?: number) => {
  if (status === null || status === undefined) return ''
  return statusLabelMap.value[status]
}

onMounted(() => {
  loadStatusOptions()
})
</script>

<style scoped lang="scss">
.post-content {
  white-space: pre-wrap;
  line-height: 1.6;
}

.image-list {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.post-image {
  width: 80px;
  height: 80px;
  border-radius: 6px;
}

.post-metrics {
  display: flex;
  gap: 16px;
  color: #606266;
}
</style>
