<template>
  <el-card>
    <ProTable
      ref="proTable"
      :dataCallback="dataCallback"
      :columns="columns"
      :requestApi="getVectorDocumentPage"
      :initParam="initParam"
      :stripe="true"
    >
      <template #tableHeader>
        <el-button type="primary" icon="Upload" @click="openUploadDialog">
          上传文档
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
          type="warning"
          link
          icon="UploadFilled"
          @click="openReplaceDialog(scope.row)"
        >
          替换
        </el-button>
        <el-button
          type="danger"
          link
          icon="Delete"
          @click="removeHandle(scope.row)"
        >
          删除
        </el-button>
      </template>
    </ProTable>
  </el-card>

  <!-- 上传文档弹窗 -->
  <el-dialog v-model="uploadDialogVisible" title="上传文档" width="520px">
    <el-form :model="uploadForm" label-width="90px">
      <el-form-item label="文档名称">
        <el-input
          v-model="uploadForm.documentName"
          placeholder="可选，默认使用文件名"
        />
      </el-form-item>
      <el-form-item label="上传文件">
        <el-upload
          :action="UPLOAD_VECTOR_DOCUMENT_URL"
          :headers="uploadHeaders"
          :data="{ documentName: uploadForm.documentName }"
          :limit="1"
          :auto-upload="true"
          accept=".md,.txt"
          :on-success="uploadSuccess"
          :on-error="uploadError"
        >
          <el-button type="primary">选择文件</el-button>
          <template #tip>
            <div class="upload-tip">仅支持 md / txt 文档</div>
          </template>
        </el-upload>
      </el-form-item>
    </el-form>
  </el-dialog>

  <!-- 替换文档弹窗 -->
  <el-dialog v-model="replaceDialogVisible" title="替换文件" width="520px">
    <el-form label-width="90px">
      <el-form-item label="当前文档">
        <el-input v-model="replaceForm.documentName" disabled />
      </el-form-item>
      <el-form-item label="新文件">
        <el-upload
          :action="replaceUploadUrl"
          :headers="uploadHeaders"
          :limit="1"
          :auto-upload="true"
          accept=".md,.txt"
          :on-success="replaceSuccess"
          :on-error="uploadError"
        >
          <el-button type="primary">选择文件</el-button>
        </el-upload>
      </el-form-item>
    </el-form>
  </el-dialog>
</template>

<script setup lang="tsx">
import { computed, reactive, ref } from 'vue'
import { ColumnProps } from '@/components/ProTable/src/types'
import ProTable from '@/components/ProTable/src/ProTable.vue'
import { useHandleData } from '@/hooks/useHandleData'
import {
  getVectorDocumentPage,
  getVectorStatusOptions,
  getReplaceVectorDocumentUrl,
  removeVectorDocumentById,
  rebuildVectorDocumentById,
  UPLOAD_VECTOR_DOCUMENT_URL,
} from '@/api/vectorManagement'
import { VectorDocumentItem } from '@/api/vectorManagement/types'
import { useUserStore } from '@/store/modules/user'
import { ElMessage } from 'element-plus'

// *获取 ProTable 元素，调用其刷新数据方法
const proTable = ref<InstanceType<typeof ProTable>>()

// 上传弹窗控制
const uploadDialogVisible = ref(false)
const replaceDialogVisible = ref(false)

// 上传表单
const uploadForm = reactive({
  documentName: '',
})

// 替换表单
const replaceForm = reactive({
  id: '',
  documentName: '',
})

// 上传 headers（携带 token）
const userStore = useUserStore()
const uploadHeaders = computed(() => ({
  'access-token': userStore.token,
}))

// 替换接口 URL
const replaceUploadUrl = computed(() => {
  if (!replaceForm.id) return ''
  return getReplaceVectorDocumentUrl(replaceForm.id)
})

/**
 * 向量状态枚举（带 Tag 类型）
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
 * 格式化文件大小
 */
function formatFileSize(size: number) {
  if (!size && size !== 0) return '-'
  if (size < 1024) return `${size} B`
  if (size < 1024 * 1024) return `${(size / 1024).toFixed(1)} KB`
  return `${(size / (1024 * 1024)).toFixed(1)} MB`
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
    prop: 'documentName',
    label: '文档名称',
    search: {
      el: 'input',
      props: { placeholder: '请输入文档名称' },
    },
  },
  { prop: 'fileName', label: '文件名' },
  { prop: 'fileType', label: '类型', width: 100 },
  {
    prop: 'fileSize',
    label: '大小',
    width: 120,
    render: ({ row }: { row: VectorDocumentItem }) => {
      return formatFileSize(row.fileSize)
    },
  },
  {
    prop: 'fileUrl',
    label: '文件链接',
    width: 120,
    render: ({ row }: { row: VectorDocumentItem }) => {
      return (
        <el-link href={row.fileUrl} target="_blank" type="primary">
          查看
        </el-link>
      )
    },
  },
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
  { prop: 'chunkCount', label: '分片数' },
  {
    prop: 'lastIndexTime',
    label: '最后索引时间',
    width: 170,
    render: ({ row }: { row: VectorDocumentItem }) => {
      return formatTime(row.lastIndexTime)
    },
  },
  { prop: 'lastError', label: '最近错误', width: 220 },
  {
    prop: 'createTime',
    label: '创建时间',
    width: 170,
    render: ({ row }: { row: VectorDocumentItem }) => {
      return formatTime(row.createTime)
    },
  },
  { prop: 'operation', label: '操作', fixed: 'right', width: 240 },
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

/**
 * 打开上传弹窗
 */
const openUploadDialog = () => {
  uploadForm.documentName = ''
  uploadDialogVisible.value = true
}

/**
 * 打开替换弹窗
 */
const openReplaceDialog = (row: VectorDocumentItem) => {
  replaceForm.id = String(row.id)
  replaceForm.documentName = row.documentName
  replaceDialogVisible.value = true
}

/**
 * 上传成功回调
 */
const uploadSuccess = (response: any) => {
  if (response?.code && response.code !== 200) {
    ElMessage.error(response?.message || '上传失败')
    return
  }
  ElMessage.success('上传成功，正在生成向量')
  uploadDialogVisible.value = false
  proTable.value?.getTableList()
}

/**
 * 替换成功回调
 */
const replaceSuccess = (response: any) => {
  if (response?.code && response.code !== 200) {
    ElMessage.error(response?.message || '替换失败')
    return
  }
  ElMessage.success('替换成功，正在重建向量')
  replaceDialogVisible.value = false
  proTable.value?.getTableList()
}

/**
 * 上传失败回调
 */
const uploadError = (err: any) => {
  ElMessage.error(err?.message || '上传失败')
}

/**
 * 重建单个文档向量
 */
const rebuildHandle = async (row: VectorDocumentItem) => {
  await useHandleData(
    rebuildVectorDocumentById as any,
    row.id,
    `重建${row.documentName}向量`,
  )
  proTable.value?.getTableList()
}

/**
 * 删除文档向量
 */
const removeHandle = async (row: VectorDocumentItem) => {
  await useHandleData(
    removeVectorDocumentById as any,
    row.id,
    `删除${row.documentName}文档`,
  )
  proTable.value?.getTableList()
}
</script>

<style scoped lang="scss">
.upload-tip {
  color: #64748b;
  font-size: 12px;
}
</style>
