<template>
  <div class="report-history-page">
    <van-nav-bar title="我的举报" left-arrow fixed placeholder @click-left="handleBack" />

    <div class="status-tabs">
      <button
        v-for="tab in statusTabs"
        :key="String(tab.value)"
        class="status-tab"
        :class="{ active: activeStatus === tab.value }"
        @click="activeStatus = tab.value"
      >
        {{ tab.label }}
      </button>
    </div>

    <PullDownRefreshContainer
      :request="loadReportList"
      ref="pullDownRefreshContainerRef"
      class="list-wrapper"
    >
      <div v-if="reportList.length > 0" class="report-list">
        <div v-for="item in reportList" :key="item.id" class="report-card" @click="openDetail(item)">
          <div class="card-header">
            <div class="post-title">{{ item.postTitle || `帖子#${item.postId}` }}</div>
            <div class="status-tag" :class="statusClass(item.status)">
              {{ item.statusName || statusLabel(item.status) }}
            </div>
          </div>
          <div class="card-reason">举报理由：{{ item.reason || "-" }}</div>
          <div class="card-meta">
            <span>举报时间：{{ formatTime(item.createTime) }}</span>
            <span v-if="item.handleTime">处理时间：{{ formatTime(item.handleTime) }}</span>
          </div>
        </div>
      </div>
      <van-empty v-else description="暂无举报记录" image="search" />
    </PullDownRefreshContainer>

    <van-popup v-model:show="detailVisible" round position="bottom" :style="{ height: '76%' }">
      <div class="detail-panel">
        <div class="detail-header">
          <span>举报详情</span>
          <van-icon name="cross" size="18" @click="detailVisible = false" />
        </div>
        <div v-if="detailLoading" class="detail-loading">
          <van-loading type="spinner" size="24" />
        </div>
        <div v-else-if="detailData" class="detail-content">
          <div class="detail-item">
            <div class="label">帖子标题</div>
            <div class="value">{{ detailData.postTitle || `帖子#${detailData.postId}` }}</div>
          </div>
          <div class="detail-item">
            <div class="label">帖子状态</div>
            <div class="value">{{ detailData.postStatusName || "-" }}</div>
          </div>
          <div class="detail-item">
            <div class="label">举报状态</div>
            <div class="value">{{ detailData.statusName || statusLabel(detailData.status) }}</div>
          </div>
          <div class="detail-item">
            <div class="label">举报理由</div>
            <div class="value">{{ detailData.reason || "-" }}</div>
          </div>
          <div class="detail-item">
            <div class="label">处理说明</div>
            <div class="value">{{ detailData.handleRemark || "待处理" }}</div>
          </div>
          <div class="detail-item">
            <div class="label">举报时间</div>
            <div class="value">{{ formatTime(detailData.createTime) }}</div>
          </div>
          <div class="detail-item">
            <div class="label">处理时间</div>
            <div class="value">{{ detailData.handleTime ? formatTime(detailData.handleTime) : "待处理" }}</div>
          </div>
          <div class="detail-item">
            <div class="label">帖子内容</div>
            <div class="value pre-wrap">{{ detailData.postContent || "-" }}</div>
          </div>
          <div class="detail-item">
            <div class="label">帖子图片</div>
            <div class="image-list" v-if="detailData.postImageUrls?.length">
              <van-image
                v-for="(img, index) in detailData.postImageUrls"
                :key="index"
                :src="img"
                fit="cover"
                class="post-image"
                @click="previewImages(detailData.postImageUrls, index)"
              />
            </div>
            <div class="value" v-else>-</div>
          </div>
        </div>
      </div>
    </van-popup>
  </div>
</template>

<script setup lang="ts" name="ReportHistory">
import { ref, watch } from "vue";
import { useRouter } from "vue-router";
import { showImagePreview, showToast } from "vant";
import PullDownRefreshContainer from "@/components/PullDownRefreshContainer/PullDownRefreshContainer.vue";
import { getMyPostReportDetail, getMyPostReportPage } from "@/api/post";
import type {
  PostReportRecordDetailInterface,
  PostReportRecordItemInterface
} from "@/api/post/types";

type ReqPage = {
  current: number;
  size: number;
};

const router = useRouter();
const pullDownRefreshContainerRef = ref<InstanceType<typeof PullDownRefreshContainer>>();

const statusTabs = [
  { value: "all", label: "全部" },
  { value: 0, label: "待处理" },
  { value: 1, label: "举报成功" },
  { value: 2, label: "举报未通过" }
] as const;

const activeStatus = ref<(typeof statusTabs)[number]["value"]>("all");
const reportList = ref<PostReportRecordItemInterface[]>([]);

const detailVisible = ref(false);
const detailLoading = ref(false);
const detailData = ref<PostReportRecordDetailInterface | null>(null);

const statusClass = (status: number) => {
  if (status === 1) return "approved";
  if (status === 2) return "rejected";
  return "pending";
};

const statusLabel = (status?: number) => {
  if (status === 1) return "举报成功";
  if (status === 2) return "举报未通过";
  return "待处理";
};

const formatTime = (time?: string) => {
  if (!time) return "-";
  const date = new Date(time);
  if (Number.isNaN(date.getTime())) return time;
  const yyyy = date.getFullYear();
  const MM = String(date.getMonth() + 1).padStart(2, "0");
  const dd = String(date.getDate()).padStart(2, "0");
  const hh = String(date.getHours()).padStart(2, "0");
  const mm = String(date.getMinutes()).padStart(2, "0");
  const ss = String(date.getSeconds()).padStart(2, "0");
  return `${yyyy}-${MM}-${dd} ${hh}:${mm}:${ss}`;
};

const loadReportList = async (pageInfo: ReqPage) => {
  try {
    const status = activeStatus.value === "all" ? undefined : activeStatus.value;
    const res = await getMyPostReportPage(pageInfo.current, pageInfo.size, { status });

    if (pageInfo.current === 1) {
      reportList.value = res.data.records;
    } else {
      reportList.value.push(...res.data.records);
    }

    pullDownRefreshContainerRef.value?.setFinished(reportList.value.length >= res.data.total);
  } catch (error) {
    console.error("加载举报记录失败:", error);
  }
};

const openDetail = async (item: PostReportRecordItemInterface) => {
  detailVisible.value = true;
  detailLoading.value = true;
  detailData.value = null;
  try {
    const res = await getMyPostReportDetail(item.id);
    detailData.value = res.data;
  } catch (error) {
    showToast("加载详情失败");
    detailVisible.value = false;
  } finally {
    detailLoading.value = false;
  }
};

const previewImages = (images: string[], startPosition = 0) => {
  showImagePreview({
    images,
    startPosition
  });
};

const handleBack = () => {
  router.back();
};

watch(activeStatus, () => {
  reportList.value = [];
  pullDownRefreshContainerRef.value?.onRefresh();
});
</script>

<style scoped lang="less">
.report-history-page {
  min-height: 100vh;
  background: #f7f8fa;
}

.status-tabs {
  position: sticky;
  top: 46px;
  z-index: 9;
  display: flex;
  gap: 10px;
  overflow-x: auto;
  padding: 12px 12px 8px;
  background: #f7f8fa;
}

.status-tab {
  border: 1px solid #d9dde3;
  border-radius: 999px;
  background: #fff;
  color: #606266;
  font-size: 12px;
  line-height: 1;
  padding: 8px 14px;
  white-space: nowrap;
}

.status-tab.active {
  background: #1989fa;
  border-color: #1989fa;
  color: #fff;
}

.list-wrapper {
  min-height: calc(100vh - 100px);
}

.report-list {
  padding: 8px 12px 16px;
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.report-card {
  background: #fff;
  border-radius: 12px;
  padding: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.03);
}

.card-header {
  display: flex;
  align-items: center;
  gap: 8px;
}

.post-title {
  flex: 1;
  font-size: 15px;
  font-weight: 600;
  color: #1f2329;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.status-tag {
  padding: 2px 8px;
  border-radius: 999px;
  font-size: 12px;
}

.status-tag.pending {
  background: #fff7e6;
  color: #ad6800;
}

.status-tag.approved {
  background: #f0f9eb;
  color: #389e0d;
}

.status-tag.rejected {
  background: #fff1f0;
  color: #cf1322;
}

.card-reason {
  margin-top: 10px;
  font-size: 13px;
  color: #606266;
  line-height: 1.6;
}

.card-meta {
  margin-top: 10px;
  display: flex;
  flex-direction: column;
  gap: 4px;
  font-size: 12px;
  color: #8a919f;
}

.detail-panel {
  height: 100%;
  display: flex;
  flex-direction: column;
}

.detail-header {
  height: 48px;
  border-bottom: 1px solid #f2f3f5;
  padding: 0 14px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  font-size: 15px;
  font-weight: 600;
}

.detail-loading {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
}

.detail-content {
  flex: 1;
  overflow-y: auto;
  padding: 10px 14px 20px;
}

.detail-item {
  padding: 10px 0;
  border-bottom: 1px solid #f6f7f9;
}

.detail-item .label {
  font-size: 12px;
  color: #8a919f;
  margin-bottom: 6px;
}

.detail-item .value {
  font-size: 14px;
  color: #1f2329;
  line-height: 1.6;
}

.pre-wrap {
  white-space: pre-wrap;
}

.image-list {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.post-image {
  width: 88px;
  height: 88px;
  border-radius: 8px;
  overflow: hidden;
}
</style>
