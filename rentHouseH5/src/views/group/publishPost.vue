<template>
  <div class="publish-post-page">
    <van-nav-bar
      title="发布帖子"
      left-text="取消"
      right-text="发布"
      @click-left="handleCancel"
      @click-right="handlePublish"
      :fixed="true"
      :placeholder="true"
    />

    <div class="form-content">
      <!-- 标题输入 -->
      <van-field
        v-model="form.title"
        placeholder="标题（选填）"
        maxlength="100"
        show-word-limit
        class="title-field"
      />

      <!-- 内容输入 -->
      <van-field
        v-model="form.content"
        type="textarea"
        placeholder="分享你的生活..."
        :autosize="{ minHeight: 200, maxHeight: 400 }"
        maxlength="2000"
        show-word-limit
        class="content-field"
      />

      <!-- 图片上传 -->
      <div class="upload-section">
        <div class="section-label">图片（选填，最多9张）</div>
        <ImageUploader v-model="form.imageUrls" :max-count="9" />
      </div>

      <!-- 提示信息 -->
      <div class="tips">
        <van-icon name="info-o" />
        <span>请文明发帖，遵守社区规范</span>
      </div>
    </div>

    <!-- 加载动画 -->
    <van-overlay :show="publishing">
      <div class="loading-wrapper">
        <van-loading type="spinner" size="40" color="#1989fa">
          发布中...
        </van-loading>
      </div>
    </van-overlay>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from "vue";
import { useRouter } from "vue-router";
import { showToast, showConfirmDialog } from "vant";
import ImageUploader from "@/components/ImageUploader/ImageUploader.vue";
import { publishPost } from "@/api/post";

const router = useRouter();

const form = reactive({
  title: "",
  content: "",
  imageUrls: [] as string[],
});

const publishing = ref(false);

// 取消发布
const handleCancel = async () => {
  // 如果有内容，提示用户确认
  if (form.content.trim() || form.imageUrls.length > 0) {
    try {
      await showConfirmDialog({
        title: "确认取消",
        message: "确定要放弃此次编辑吗？",
      });
      router.back();
    } catch (error) {
      // 用户取消
    }
  } else {
    router.back();
  }
};

// 发布帖子
const handlePublish = async () => {
  // 验证内容
  if (!form.content.trim()) {
    showToast("请输入内容");
    return;
  }

  if (form.content.length > 2000) {
    showToast("内容不能超过2000字");
    return;
  }

  try {
    publishing.value = true;

    await publishPost({
      title: form.title.trim() || undefined,
      content: form.content.trim(),
      imageUrls: form.imageUrls.length > 0 ? form.imageUrls : undefined,
    });

    showToast("发布成功");

    // 返回列表页并刷新
    router.push({ 
      name: "Group",
      query: { refresh: Date.now() } // 添加时间戳触发刷新
    });
  } catch (error) {
    showToast("发布失败，请重试");
  } finally {
    publishing.value = false;
  }
};
</script>

<style lang="less" scoped>
.publish-post-page {
  min-height: 100vh;
  background: #f7f8fa;

  :deep(.van-nav-bar) {
    .van-nav-bar__text {
      color: #1989fa;
      font-size: 15px;
    }

    .van-nav-bar__title {
      font-weight: 600;
    }
  }

  .form-content {
    padding: 16px;

    .title-field {
      margin-bottom: 12px;
      background: #fff;
      border-radius: 8px;
      overflow: hidden;

      :deep(.van-field__control) {
        font-size: 16px;
        font-weight: 600;
      }
    }

    .content-field {
      background: #fff;
      border-radius: 8px;
      overflow: hidden;

      :deep(.van-field__control) {
        font-size: 15px;
        line-height: 1.6;
      }
    }

    .upload-section {
      margin-top: 20px;
      padding: 16px;
      background: #fff;
      border-radius: 8px;

      .section-label {
        font-size: 15px;
        font-weight: 600;
        color: #323233;
        margin-bottom: 12px;
      }
    }

    .tips {
      display: flex;
      align-items: center;
      gap: 8px;
      margin-top: 16px;
      padding: 12px;
      background: #fff3e0;
      border-radius: 8px;
      font-size: 13px;
      color: #ff9800;

      .van-icon {
        flex-shrink: 0;
      }
    }
  }

  .loading-wrapper {
    display: flex;
    align-items: center;
    justify-content: center;
    height: 100%;
  }
}
</style>

