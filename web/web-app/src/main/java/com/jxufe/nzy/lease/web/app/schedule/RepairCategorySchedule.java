package com.jxufe.nzy.lease.web.app.schedule;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.jxufe.nzy.lease.common.constant.RedisConstant;
import com.jxufe.nzy.lease.web.app.mapper.RepairCategoryMapper;
import com.jxufe.nzy.lease.web.app.vo.repair.RepairCategoryCandidateVo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;


/**
 * 报修类别定时任务
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class RepairCategorySchedule {

    private final RepairCategoryMapper repairCategoryMapper;

    /**
     * 使用 StringRedisTemplate 存储「可读的 JSON」到 Redis，避免 JDK 序列化导致不可读/不可跨语言。
     */
    private final StringRedisTemplate stringRedisTemplate;

    private final ObjectMapper objectMapper;

    /**
     * 每天 00:10 执行一次报修类别缓存更新操作
     */
    @Scheduled(cron = "0 10 0 * * *")
    public void refreshRepairCategoryCache() {
        String categoriesKey = RedisConstant.APP_REPAIR_AI_CATEGORIES_KEY;
        List<RepairCategoryCandidateVo> candidates = repairCategoryMapper.listEnabledSecondLevelWithParent();
        if (candidates == null || candidates.isEmpty()) {
            // 无可用类别时删除缓存，避免误用旧数据
            try {
                stringRedisTemplate.delete(categoriesKey);
            } catch (Exception ignored) {
                // ignore
            }
            return;
        }

        try {
            stringRedisTemplate.opsForValue()
                    .set(categoriesKey, objectMapper.writeValueAsString(candidates));
        } catch (Exception e) {
            // 定时任务不应因序列化异常中断调度线程，记录日志即可
            log.warn("刷新报修类别 AI 候选缓存失败，key={}", categoriesKey, e);
        }
    }

}
