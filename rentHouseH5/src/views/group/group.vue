<template>
  <div class="group-page">
    <div class="header-bg">
      <div class="bg-overlay"></div>
      <van-image
        src="https://images.unsplash.com/photo-1558036117-15d82a90b9b1?ixlib=rb-1.2.1&auto=format&fit=crop&w=1350&q=80"
        fit="cover"
        height="220px"
        class="bg-image"
      >
        <template #loading>
          <div class="bg-placeholder"></div>
        </template>
      </van-image>
      <div class="header-content">
        <h1 class="page-title">寓见圈子</h1>
        <p class="page-subtitle">分享生活，连接邻里</p>
      </div>
    </div>

    <div class="content-wrapper">
      <div class="tabs-container">
        <van-tabs
          v-model:active="activeTab"
          @change="handleTabChange"
          class="sort-tabs"
          background="transparent"
          :border="false"
          title-active-color="#333"
          title-inactive-color="#999"
        >
          <van-tab title="最新发布" name="time" />
          <van-tab title="热门讨论" name="hot" />
        </van-tabs>
      </div>

      <PullDownRefreshContainer
        :request="loadPosts"
        ref="pullDownRefreshContainerRef"
        class="posts-container"
      >
        <div v-if="postList.length > 0" class="posts-list">
          <PostCard
            v-for="post in postList"
            :key="post.id"
            :post="post"
            :statusLabelMap="statusLabelMap"
            @click="handlePostClick"
            @like="handlePostLike"
          />
        </div>
        <van-empty v-else description="还没有帖子，快来发第一条吧~" image="search" />
      </PullDownRefreshContainer>
    </div>

    <div class="fab-button" @click="handlePublish">
      <van-icon name="plus" size="24" />
    </div>
  </div>
</template>

<script setup lang="ts" name="Group">
import { computed, onActivated, ref, watch } from "vue";
import { useRoute, useRouter } from "vue-router";
import PullDownRefreshContainer from "@/components/PullDownRefreshContainer/PullDownRefreshContainer.vue";
import PostCard from "@/components/PostCard/PostCard.vue";
import { getPostList, getPostStatusOptions } from "@/api/post";
import type { PostItemInterface, PostStatusOption } from "@/api/post/types";

const router = useRouter();
const route = useRoute();
const pullDownRefreshContainerRef = ref<InstanceType<typeof PullDownRefreshContainer>>();

const activeTab = ref<"time" | "hot">("time");
const postList = ref<PostItemInterface[]>([]);
const pageSize = 10;
const statusOptions = ref<PostStatusOption[]>([]);

const statusLabelMap = computed<Record<number, string>>(() => {
  const map: Record<number, string> = {};
  statusOptions.value.forEach(option => {
    map[option.value] = option.label;
  });
  return map;
});

type ReqPage = {
  current: number;
  size: number;
};

const loadPosts = async (pageInfo: ReqPage) => {
  try {
    const { current, size } = pageInfo;
    const res = await getPostList(current, size || pageSize, {
      sortType: activeTab.value
    });

    if (current === 1) {
      postList.value = res.data.records;
    } else {
      postList.value.push(...res.data.records);
    }

    pullDownRefreshContainerRef.value?.setFinished(postList.value.length >= res.data.total);
  } catch (error) {
    console.error("加载帖子失败:", error);
  }
};

const loadStatusOptions = async () => {
  try {
    const res = await getPostStatusOptions();
    statusOptions.value = res.data || [];
  } catch (error) {
    statusOptions.value = [];
  }
};

const handleTabChange = () => {
  postList.value = [];
  pullDownRefreshContainerRef.value?.onRefresh();
};

const handlePostClick = (post: PostItemInterface) => {
  router.push({
    name: "PostDetail",
    query: { id: post.id }
  });
};

const handlePostLike = (postId: number, isLiked: boolean) => {
  const post = postList.value.find(p => p.id === postId);
  if (post) {
    post.isLiked = isLiked;
    post.likeCount += isLiked ? 1 : -1;
  }
};

const handlePublish = () => {
  router.push({ name: "PublishPost" });
};

watch(
  () => route.query.refresh,
  () => {
    if (route.query.refresh) {
      pullDownRefreshContainerRef.value?.onRefresh();
      router.replace({ name: "Group" });
    }
  }
);

onActivated(() => {
  if (!statusOptions.value.length) {
    loadStatusOptions();
  }
  if (route.query.refresh) {
    pullDownRefreshContainerRef.value?.onRefresh();
    router.replace({ name: "Group" });
  }
});
</script>

<style lang="less" scoped>
.group-page {
  min-height: 100vh;
  background: #f7f8fa;
  padding-bottom: 60px;

  .header-bg {
    width: 100%;
    height: 220px;
    position: relative;
    overflow: hidden;

    .bg-image {
      width: 100%;
      height: 100%;
      animation: bgZoom 20s infinite alternate;
    }

    .bg-overlay {
      position: absolute;
      top: 0;
      left: 0;
      width: 100%;
      height: 100%;
      background: linear-gradient(to bottom, rgba(0, 0, 0, 0.1) 0%, rgba(0, 0, 0, 0.4) 100%);
      z-index: 1;
    }

    .bg-placeholder {
      width: 100%;
      height: 100%;
      background: #e0e0e0;
    }

    .header-content {
      position: absolute;
      bottom: 60px;
      left: 20px;
      right: 20px;
      z-index: 2;
      color: #fff;
      text-shadow: 0 2px 4px rgba(0, 0, 0, 0.3);

      .page-title {
        font-size: 28px;
        font-weight: 800;
        margin: 0;
        letter-spacing: 1px;
      }

      .page-subtitle {
        font-size: 14px;
        margin: 6px 0 0 0;
        opacity: 0.9;
        font-weight: 500;
      }
    }
  }

  .content-wrapper {
    position: relative;
    margin-top: -40px;
    z-index: 3;
    padding: 0 12px;

    .tabs-container {
      background: rgba(255, 255, 255, 0.95);
      backdrop-filter: blur(10px);
      border-radius: 16px;
      padding: 4px;
      box-shadow: 0 4px 16px rgba(0, 0, 0, 0.06);
      margin-bottom: 16px;
    }

    .sort-tabs {
      :deep(.van-tabs__wrap) {
        height: 40px;
      }

      :deep(.van-tab) {
        font-size: 15px;
        font-weight: 500;
        color: #666;
        transition: all 0.3s;
      }

      :deep(.van-tab--active) {
        font-weight: 600;
        font-size: 16px;
      }

      :deep(.van-tabs__line) {
        background: linear-gradient(90deg, #1989fa 0%, #36cfc9 100%);
        width: 20px !important;
        height: 3px;
        bottom: 6px;
        border-radius: 3px;
      }
    }

    .posts-container {
      min-height: 60vh;

      .posts-list {
        display: flex;
        flex-direction: column;
        gap: 12px;
        padding-bottom: 20px;
      }
    }
  }

  .fab-button {
    position: fixed;
    right: 20px;
    bottom: 90px;
    width: 56px;
    height: 56px;
    border-radius: 50%;
    background: linear-gradient(135deg, #1989fa 0%, #36cfc9 100%);
    box-shadow: 0 4px 16px rgba(25, 137, 250, 0.4);
    display: flex;
    align-items: center;
    justify-content: center;
    color: #fff;
    cursor: pointer;
    transition: all 0.3s cubic-bezier(0.175, 0.885, 0.32, 1.275);
    z-index: 99;
    animation: pulse 3s infinite;

    &:active {
      transform: scale(0.9);
    }
  }
}

@keyframes bgZoom {
  0% {
    transform: scale(1);
  }
  100% {
    transform: scale(1.1);
  }
}

@keyframes pulse {
  0% {
    box-shadow: 0 0 0 0 rgba(25, 137, 250, 0.4);
  }
  70% {
    box-shadow: 0 0 0 10px rgba(25, 137, 250, 0);
  }
  100% {
    box-shadow: 0 0 0 0 rgba(25, 137, 250, 0);
  }
}
</style>
