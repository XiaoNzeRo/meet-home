<template>
  <el-card>
    <ProTable
      ref="proTable"
      :columns="columns"
      :requestApi="requestReportPage"
      :dataCallback="dataCallback"
      :stripe="true"
    >
      <template #operation="scope">
        <el-button type="primary" icon="View" @click="openDetail(scope.row)">
          详情
        </el-button>
        <el-button
          v-if="scope.row.status === REPORT_STATUS.PENDING"
          type="success"
          icon="CircleCheck"
          @click="approveReport(scope.row)"
        >
          通过
        </el-button>
        <el-button
          v-if="scope.row.status === REPORT_STATUS.PENDING"
          type="danger"
          icon="CircleClose"
          @click="rejectReport(scope.row)"
        >
          驳回
        </el-button>
      </template>
    </ProTable>

    <el-dialog v-model="detailVisible" title="举报详情" width="760px">
      <el-skeleton v-if="detailLoading" :rows="7" animated />
      <el-descriptions v-else-if="detailData" :column="1" border>
        <el-descriptions-item label="帖子标题">
          {{ detailData.postTitle || "-" }}
        </el-descriptions-item>
        <el-descriptions-item label="帖子内容">
          <div class="post-content">{{ detailData.postContent || "-" }}</div>
        </el-descriptions-item>
        <el-descriptions-item label="帖子状态">
          {{ getPostStatusLabel(detailData.postStatus) || "-" }}
        </el-descriptions-item>
        <el-descriptions-item label="举报理由">
          <div class="post-content">{{ detailData.reason || "-" }}</div>
        </el-descriptions-item>
        <el-descriptions-item label="举报人">
          {{ detailData.reporterNickname || "-" }}
        </el-descriptions-item>
        <el-descriptions-item label="被举报人">
          {{ detailData.reportedUserNickname || "-" }}
        </el-descriptions-item>
        <el-descriptions-item label="举报时间">
          {{ detailData.createTime || "-" }}
        </el-descriptions-item>
        <el-descriptions-item label="处理状态">
          {{ getReportStatusLabel(detailData.status) || "-" }}
        </el-descriptions-item>
        <el-descriptions-item label="处理说明">
          {{ detailData.handleRemark || "-" }}
        </el-descriptions-item>
        <el-descriptions-item label="处理时间">
          {{ detailData.handleTime || "-" }}
        </el-descriptions-item>
        <el-descriptions-item label="帖子图片">
          <div v-if="detailData.postImageUrls?.length" class="image-list">
            <el-image
              v-for="(img, idx) in detailData.postImageUrls"
              :key="idx"
              :src="img"
              :preview-src-list="detailData.postImageUrls"
              fit="cover"
              class="post-image"
            />
          </div>
          <span v-else>-</span>
        </el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </el-card>
</template>

<script setup lang="ts">
import { onMounted, ref } from "vue";
import { ElMessage, ElMessageBox } from "element-plus";
import { ColumnProps } from "@/components/ProTable/src/types";
import ProTable from "@/components/ProTable/src/ProTable.vue";
import {
  getCommunityPostReportDetail,
  getCommunityPostReportPage,
  getCommunityPostStatusOptions,
  getCommunityReportStatusOptions,
  handleCommunityPostReport
} from "@/api/communityManagement";
import type { PostReportDetail, PostReportItem } from "@/api/communityManagement/types";

const REPORT_STATUS = {
  PENDING: 0,
  APPROVED: 1,
  REJECTED: 2
} as const;

const proTable = ref<InstanceType<typeof ProTable>>();
const detailVisible = ref(false);
const detailLoading = ref(false);
const detailData = ref<PostReportDetail | null>(null);
const reportStatusLabelMap = ref<Record<number, string>>({});
const postStatusLabelMap = ref<Record<number, string>>({});

const columns: ColumnProps<PostReportItem>[] = [
  {
    prop: "postId",
    label: "帖子ID",
    search: { el: "input", props: { placeholder: "请输入帖子ID" } },
    width: 90
  },
  {
    prop: "postTitle",
    label: "帖子标题",
    search: { el: "input", props: { placeholder: "请输入标题" } },
    minWidth: 160
  },
  {
    prop: "reporterNickname",
    label: "举报人",
    search: { el: "input", props: { placeholder: "请输入举报人昵称" } },
    minWidth: 120
  },
  {
    prop: "reportedUserNickname",
    label: "被举报人",
    search: { el: "input", props: { placeholder: "请输入被举报人昵称" } },
    minWidth: 120
  },
  {
    prop: "reason",
    label: "举报理由",
    minWidth: 200
  },
  {
    prop: "status",
    label: "处理状态",
    enum: getCommunityReportStatusOptions,
    isFilterEnum: true,
    search: { el: "select", props: { placeholder: "请选择状态" } },
    minWidth: 100
  },
  {
    prop: "createTime",
    label: "举报时间",
    minWidth: 160,
    search: {
      el: "date-picker",
      key: "createTimeRange",
      props: {
        type: "daterange",
        valueFormat: "YYYY-MM-DD HH:mm:ss"
      }
    }
  },
  { prop: "operation", label: "操作", fixed: "right", width: 220 }
];

const requestReportPage = (params: any) => {
  const { createTimeRange, ...rest } = params;
  const [startTime, endTime] = createTimeRange || [];
  return getCommunityPostReportPage({
    ...rest,
    startTime,
    endTime
  });
};

const dataCallback = (data: any) => {
  return {
    list: data?.records,
    total: data?.total
  };
};

const openDetail = async (row: PostReportItem) => {
  detailVisible.value = true;
  detailLoading.value = true;
  detailData.value = null;
  try {
    const res = await getCommunityPostReportDetail(row.id);
    detailData.value = res.data;
  } finally {
    detailLoading.value = false;
  }
};

const promptHandleRemark = async (title: string, placeholder: string) => {
  const { value } = await ElMessageBox.prompt("请输入处理说明", title, {
    confirmButtonText: "确定",
    cancelButtonText: "取消",
    inputType: "textarea",
    inputPlaceholder: placeholder,
    inputValidator: (val: string) => {
      if (!val || !val.trim()) return "处理说明不能为空";
      if (val.trim().length > 200) return "处理说明不能超过200字";
      return true;
    }
  });
  return value.trim();
};

const approveReport = async (row: PostReportItem) => {
  try {
    const handleRemark = await promptHandleRemark("通过举报", "请填写违规处理原因");
    await handleCommunityPostReport({
      id: row.id,
      approved: true,
      handleRemark
    });
    ElMessage.success("处理成功");
    proTable.value?.getTableList();
  } catch (err: any) {
    if (err === "cancel" || err === "close") return;
  }
};

const rejectReport = async (row: PostReportItem) => {
  try {
    const handleRemark = await promptHandleRemark("驳回举报", "请填写驳回原因");
    await handleCommunityPostReport({
      id: row.id,
      approved: false,
      handleRemark
    });
    ElMessage.success("驳回成功");
    proTable.value?.getTableList();
  } catch (err: any) {
    if (err === "cancel" || err === "close") return;
  }
};

const loadStatusOptions = async () => {
  try {
    const reportRes = await getCommunityReportStatusOptions();
    const reportMap: Record<number, string> = {};
    (reportRes.data || []).forEach(item => {
      reportMap[item.value] = item.label;
    });
    reportStatusLabelMap.value = reportMap;
  } catch (error) {
    reportStatusLabelMap.value = {};
  }

  try {
    const postRes = await getCommunityPostStatusOptions();
    const postMap: Record<number, string> = {};
    (postRes.data || []).forEach(item => {
      postMap[item.value] = item.label;
    });
    postStatusLabelMap.value = postMap;
  } catch (error) {
    postStatusLabelMap.value = {};
  }
};

const getReportStatusLabel = (status?: number) => {
  if (status === null || status === undefined) return "";
  return reportStatusLabelMap.value[status];
};

const getPostStatusLabel = (status?: number) => {
  if (status === null || status === undefined) return "";
  return postStatusLabelMap.value[status];
};

onMounted(() => {
  loadStatusOptions();
});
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
</style>
