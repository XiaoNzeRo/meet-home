package com.jxufe.nzy.lease.web.app.service.ai.context;

import com.jxufe.nzy.lease.common.constant.RedisConstant;
import com.jxufe.nzy.lease.web.app.vo.ai.RepairCategorySuggestionVo;
import lombok.Data;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 报修 AI 上下文存储（内存）。
 * 说明：避免将图片 base64 放入提示词，按用户维度保留短期上下文。
 */
@Service
public class RepairAiContextStore {

    /**
     * 单用户最多保留图片数量。
     */
    private static final int MAX_IMAGES_PER_USER = 3;

    /**
     * 上下文有效期（毫秒），默认 10 分钟。
     */
    private static final long TTL_MILLIS = RedisConstant.REPAIR_CONTEXT_TTL_MILLIS;

    private final Map<Long, RepairContext> store = new ConcurrentHashMap<>();

    /**
     * 放入图片
     * @param userId 用户 id
     * @param base64 图片 base64 字符串
     * @param originalFilename 原始文件名
     */
    public void putImage(Long userId, String base64, String originalFilename) {
        if (userId == null || base64 == null || originalFilename == null) {
            return;
        }

        RepairContext context = store.computeIfAbsent(userId, k -> new RepairContext());
        context.refresh();
        context.addImage(new RepairImagePayload(base64, originalFilename,
                Instant.now().toEpochMilli()));
    }

    /**
     * 放入建议
     * @param userId 用户 id
     * @param suggestion LLM 建议
     */
    public void putCategorySuggestion(Long userId, RepairCategorySuggestionVo suggestion) {
        if (userId == null || suggestion == null) {
            return;
        }

        RepairContext context = store.computeIfAbsent(userId, k -> new RepairContext());
        context.refresh();
        context.setSuggestion(suggestion);
    }

    /**
     * 获取对应用户的上下文信息
     * @param userId 用户 id
     * @return 对应用户的上下文信息
     */
    public RepairContext getContext(Long userId) {
        // userId 不存在
        if (userId == null) {
            return null;
        }

        // 上下文不存在
        RepairContext context = store.get(userId);
        if (context == null) {
            return null;
        }

        // 上下文过期了
        if (context.isExpired()) {
            store.remove(userId);
            return null;
        }

        return context;
    }

    /**
     * 清空对应用户的上下文
     * @param userId 用户 id
     */
    public void clear(Long userId) {
        if (userId == null) {
            return;
        }

        store.remove(userId);
    }

    /**
     * 报修上下文对象。
     */
    @Data
    public static class RepairContext {
        private long lastUpdatedAt;
        private final Deque<RepairImagePayload> images = new ArrayDeque<>();
        private RepairCategorySuggestionVo suggestion;

        private void refresh() {
            this.lastUpdatedAt = System.currentTimeMillis();
        }

        private boolean isExpired() {
            return System.currentTimeMillis() - lastUpdatedAt > TTL_MILLIS;
        }

        private void addImage(RepairImagePayload payload) {
            images.addLast(payload);
            while (images.size() > MAX_IMAGES_PER_USER) {
                images.removeFirst();
            }
        }
    }

    /**
     * 图片载荷（base64 + 原始文件名）。
     */
    @Data
    public static class RepairImagePayload {
        private final String base64;
        private final String originalFilename;
        private final long createdAt;

        public RepairImagePayload(String base64, String originalFilename, long createdAt) {
            this.base64 = base64;
            this.originalFilename = originalFilename;
            this.createdAt = createdAt;
        }
    }
}
