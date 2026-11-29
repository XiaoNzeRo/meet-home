<template>
  <div class="image-uploader">
    <van-uploader
      v-model="fileList"
      :max-count="maxCount"
      :max-size="maxSize"
      :before-read="beforeRead"
      :after-read="afterRead"
      :before-delete="beforeDelete"
      multiple
      upload-icon="photo-o"
      :deletable="deletable"
    >
      <template #preview-cover="{ file }">
        <div class="preview-cover" @click="handlePreview(file)">
          <van-icon name="eye-o" />
        </div>
      </template>
    </van-uploader>
  </div>
</template>

<script setup lang="ts">
import { ref, watch } from "vue";
import { showToast, showImagePreview } from "vant";
import type { UploaderFileListItem } from "vant";
import { uploadFile } from "@/api/file";

interface Props {
  modelValue: string[];
  maxCount?: number;
  maxSize?: number;
  deletable?: boolean;
}

const props = withDefaults(defineProps<Props>(), {
  maxCount: 9,
  maxSize: 5 * 1024 * 1024, // 5MB
  deletable: true,
});

const emit = defineEmits<{
  "update:modelValue": [value: string[]];
}>();

const fileList = ref<UploaderFileListItem[]>([]);

// 初始化文件列表
watch(
  () => props.modelValue,
  (urls) => {
    // 保留当前“上传中/失败”的条目，避免 modelValue 回写时把正在上传的图片清空
    const keepPending = fileList.value.filter(
      (it) => it.status === "uploading" || it.status === "failed"
    );

    const doneItems =
      urls && urls.length > 0
        ? urls.map((url) => ({
            url,
            isImage: true,
            status: "done" as const
          }))
        : [];

    fileList.value = [...keepPending, ...doneItems];
  },
  { immediate: true }
);

// 上传前校验
const beforeRead = (file: File | File[]) => {
  const files = Array.isArray(file) ? file : [file];
  
  for (const f of files) {
    if (!f.type.startsWith("image/")) {
      showToast("请选择图片文件");
      return false;
    }
    
    if (f.size > props.maxSize) {
      showToast(`图片大小不能超过${props.maxSize / 1024 / 1024}MB`);
      return false;
    }
  }
  
  return true;
};

// 上传后处理
const afterRead = async (fileItem: UploaderFileListItem | UploaderFileListItem[]) => {
  const items = Array.isArray(fileItem) ? fileItem : [fileItem];
  
  for (const item of items) {
    item.status = "uploading";
    item.message = "上传中...";
    
    try {
      if (item.file) {
        // 压缩图片（可选）
        const compressedFile = await compressImage(item.file);
        
        // 上传文件
        const res = await uploadFile(compressedFile);
        
        item.url = res.data;
        item.status = "done";
        item.message = "";
        
        // 更新父组件
        updateModelValue();
      }
    } catch (error) {
      item.status = "failed";
      item.message = "上传失败";
      showToast("上传失败，请重试");
    }
  }
};

// 删除前确认
const beforeDelete = (file: UploaderFileListItem, detail: { index: number }) => {
  return new Promise<boolean>((resolve) => {
    // 删除后立即更新父组件
    setTimeout(() => {
      updateModelValue();
    }, 0);
    resolve(true);
  });
};

// 图片压缩
const compressImage = (file: File): Promise<File> => {
  return new Promise((resolve) => {
    const reader = new FileReader();
    reader.onload = (e) => {
      const img = new Image();
      img.onload = () => {
        const canvas = document.createElement("canvas");
        const ctx = canvas.getContext("2d");
        
        // 设置最大尺寸
        const maxWidth = 1920;
        const maxHeight = 1920;
        let width = img.width;
        let height = img.height;
        
        if (width > maxWidth || height > maxHeight) {
          const ratio = Math.min(maxWidth / width, maxHeight / height);
          width = width * ratio;
          height = height * ratio;
        }
        
        canvas.width = width;
        canvas.height = height;
        
        ctx?.drawImage(img, 0, 0, width, height);
        
        canvas.toBlob(
          (blob) => {
            if (blob) {
              const compressedFile = new File([blob], file.name, {
                type: "image/jpeg",
                lastModified: Date.now(),
              });
              resolve(compressedFile);
            } else {
              resolve(file);
            }
          },
          "image/jpeg",
          0.8
        );
      };
      img.src = e.target?.result as string;
    };
    reader.readAsDataURL(file);
  });
};

// 预览图片
const handlePreview = (file: UploaderFileListItem) => {
  const urls = fileList.value
    .filter((item) => item.url && item.status === "done")
    .map((item) => item.url as string);
  
  const index = urls.indexOf(file.url as string);
  
  if (index >= 0 && urls.length > 0) {
    showImagePreview({
      images: urls,
      startPosition: index,
    });
  }
};

// 更新父组件值
const updateModelValue = () => {
  const urls = fileList.value
    .filter((item) => item.url && item.status === "done")
    .map((item) => item.url as string);
  
  emit("update:modelValue", urls);
};
</script>

<style lang="less" scoped>
.image-uploader {
  :deep(.van-uploader__wrapper) {
    .van-uploader__preview {
      margin: 0 8px 8px 0;
    }
    
    .van-uploader__upload {
      margin: 0 8px 8px 0;
    }
  }
}

.preview-cover {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(0, 0, 0, 0.3);
  color: #fff;
  font-size: 20px;
  opacity: 0;
  transition: opacity 0.3s;

  &:hover {
    opacity: 1;
  }
}
</style>

