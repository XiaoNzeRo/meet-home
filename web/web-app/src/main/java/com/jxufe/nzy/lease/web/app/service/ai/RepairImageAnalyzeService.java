package com.jxufe.nzy.lease.web.app.service.ai;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.jxufe.nzy.lease.common.constant.RedisConstant;
import com.jxufe.nzy.lease.web.app.mapper.RepairCategoryMapper;
import com.jxufe.nzy.lease.web.app.vo.ai.RepairCategorySuggestionVo;
import com.jxufe.nzy.lease.web.app.vo.repair.RepairCategoryCandidateVo;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 报修图片分析服务。
 * 仅负责：候选集查询 -> 图像模型调用 -> 解析/校验 -> 输出建议。
 */
@Service
public class RepairImageAnalyzeService {

    /**
     * 最大图片大小：5MB。
     */
    private static final int MAX_IMAGE_BYTES = 5 * 1024 * 1024;

    /**
     * 默认 MIME。
     */
    private static final String DEFAULT_MIME = "image/jpeg";

    private final RepairCategoryMapper repairCategoryMapper;

    private final DashScopeCompatibleVisionClient visionClient;

    private final ObjectMapper objectMapper;

    /**
     * 使用 StringRedisTemplate 存储「可读的 JSON」到 Redis。
     */
    private final StringRedisTemplate stringRedisTemplate;

    public RepairImageAnalyzeService(RepairCategoryMapper repairCategoryMapper,
                                     DashScopeCompatibleVisionClient visionClient,
                                     ObjectMapper objectMapper,
                                     StringRedisTemplate stringRedisTemplate) {
        this.repairCategoryMapper = repairCategoryMapper;
        this.visionClient = visionClient;
        this.objectMapper = objectMapper;
        this.stringRedisTemplate = stringRedisTemplate;
    }

    /**
     * 分析报修图片并返回类别建议。
     *
     * @param imageBase64   图片 Base64（可带 data: 前缀）
     * @param imageMimeType 可选 MIME 类型
     * @return 建议结果（失败时 success=false）
     */
    public RepairCategorySuggestionVo analyze(String imageBase64, String imageMimeType) {
        // 1) 校验图片是否存在
        if (!StringUtils.hasText(imageBase64)) {
            return buildFailed("未检测到图片，请重新上传清晰图片");
        }

        // 2) 解析 Base64 与 MIME，并进行大小校验
        ImagePayload payload = parseImagePayload(imageBase64, imageMimeType);
        if (!payload.success) {
            return buildFailed(payload.message);
        }

        // 3) 查询可用的二级类别候选集（包含一级类别的 ID 和名称）
        List<RepairCategoryCandidateVo> candidates;
        String categoriesKey = RedisConstant.APP_REPAIR_AI_CATEGORIES_KEY;
        String cacheJson = null;
        try {
            cacheJson = stringRedisTemplate.opsForValue().get(categoriesKey);
        } catch (Exception ignored) {
            // Redis 不可用时直接回源 DB（忽略异常，避免影响识别流程）
        }
        if (StringUtils.hasText(cacheJson)) {  // 若缓存存在，则直接从 Redis 反序列化
            try {
                candidates = objectMapper.readValue(cacheJson, objectMapper.getTypeFactory()
                        .constructCollectionType(List.class, RepairCategoryCandidateVo.class));
            } catch (JsonProcessingException e) {
                // 缓存异常则删除并回源 DB
                try {
                    stringRedisTemplate.delete(categoriesKey);
                } catch (Exception ignored) {
                    // ignore
                }
                candidates = null;
            }
        } else {
            candidates = null;
        }

        if (candidates == null || candidates.isEmpty()) {
            // 缓存未命中/异常：查询数据库并写回缓存
            candidates = repairCategoryMapper.listEnabledSecondLevelWithParent();
            if (candidates == null || candidates.isEmpty()) {
                return buildFailed("系统未配置可用的报修类别，请联系管理员");
            }

            try {
                stringRedisTemplate.opsForValue()
                        .set(categoriesKey, objectMapper.writeValueAsString(candidates));
            } catch (Exception e) {
                // 写缓存失败不影响主流程
            }
        }

        // 4) 构建提示词并调用图像模型
        String prompt = buildPrompt(candidates);
        String rawContent;
        try {
            rawContent = visionClient.callVisionModel(prompt, payload.base64, payload.mimeType);
        } catch (Exception e) {
            return buildFailed("图片识别失败，请手动选择故障类别");
        }

        // 5) 解析模型输出 JSON
        VisionPick pick = parseVisionPick(rawContent);
        if (pick == null || pick.categoryId == null) {
            return buildFailed("未能识别出明确的故障类型，请补充文字描述");
        }

        // 6) 校验 categoryId 必须来自候选集（避免模型编造）
        Map<Long, RepairCategoryCandidateVo> candidateMap = new LinkedHashMap<>();
        for (RepairCategoryCandidateVo c : candidates) {
            candidateMap.put(c.getId(), c);
        }

        RepairCategoryCandidateVo hit = candidateMap.get(pick.categoryId);
        if (hit == null) {
            return buildFailed("识别结果不在系统类别中，请手动选择");
        }

        // 7) 组装返回结果
        RepairCategorySuggestionVo result = new RepairCategorySuggestionVo();
        result.setSuccess(true);
        result.setCategoryId(hit.getId());
        result.setParentId(hit.getParentId());
        result.setCategoryName(hit.getName());
        result.setParentName(hit.getParentName());
        result.setFullName(hit.getParentName() + "-" + hit.getName());
        result.setReason(pick.reason);
        result.setConfidence(pick.confidence);
        result.setMessage("已识别出最可能的报修类别");
        return result;
    }

    /**
     * 解析图片 Base64（支持 data URL），并校验大小。
     */
    private ImagePayload parseImagePayload(String rawBase64, String mimeType) {
        try {
            String trimmed = rawBase64.trim();
            String resolvedMime = mimeType;

            // 支持 data:image/png;base64,xxxxx 的格式
            if (trimmed.startsWith("data:") && trimmed.contains(";base64,")) {
                int index = trimmed.indexOf(";base64,");
                String header = trimmed.substring("data:".length(), index);
                if (!StringUtils.hasText(resolvedMime)) {
                    resolvedMime = header;
                }
                trimmed = trimmed.substring(index + ";base64,".length());
            }

            if (!StringUtils.hasText(resolvedMime)) {
                resolvedMime = DEFAULT_MIME;
            }

            // 移除可能的换行与空格，避免 Base64 解码失败
            String normalized = trimmed.replaceAll("\\s", "");
            byte[] bytes = Base64.getDecoder().decode(normalized.getBytes(StandardCharsets.UTF_8));
            if (bytes.length > MAX_IMAGE_BYTES) {
                return ImagePayload.failed("图片大小不能超过 5MB，请压缩后再试");
            }

            return ImagePayload.ok(normalized, resolvedMime);
        } catch (IllegalArgumentException e) {
            return ImagePayload.failed("图片格式不正确，请重新上传");
        } catch (Exception e) {
            return ImagePayload.failed("图片解析失败，请重新上传清晰图片");
        }
    }

    /**
     * 构建对图像模型的提示词（要求输出严格 JSON）。
     */
    private String buildPrompt(List<RepairCategoryCandidateVo> candidates) {
        StringBuilder sb = new StringBuilder();
        sb.append("你是专业的房屋报修图像诊断专家。");
        sb.append("请根据用户上传的故障图片，从以下系统候选二级类别中选择最可能的一个。");
        sb.append("候选列表字段说明：id=二级类别ID，parentName=一级类别名，name=二级类别名。\n");
        for (RepairCategoryCandidateVo c : candidates) {
            sb.append("- id=").append(c.getId())
                    .append(", parentName=").append(c.getParentName())
                    .append(", name=").append(c.getName())
                    .append("\n");
        }
        sb.append("仅输出严格 JSON，不要输出其他文本。输出格式示例：");
        sb.append("{\"categoryId\":10,\"reason\":\"空调外机损坏\",\"confidence\":0.78,\"summary\":\"室外机破损\"}");
        return sb.toString();
    }

    /**
     * 解析模型输出为 VisionPick。
     */
    private VisionPick parseVisionPick(String raw) {
        if (!StringUtils.hasText(raw)) {
            return null;
        }
        String json = extractJson(raw.trim());
        if (!StringUtils.hasText(json)) {
            return null;
        }

        try {
            JsonNode node = objectMapper.readTree(json);
            VisionPick pick = new VisionPick();
            pick.categoryId = parseLong(node.path("categoryId"));
            pick.reason = textOrNull(node.path("reason"));
            pick.confidence = parseDouble(node.path("confidence"));
            return pick;
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * 提取 JSON 子串，兼容代码块/多余文本。
     */
    private String extractJson(String text) {
        String trimmed = text.trim();
        if (trimmed.startsWith("```")) {
            int first = trimmed.indexOf('\n');
            int lastFence = trimmed.lastIndexOf("```");
            if (first > 0 && lastFence > first) {
                trimmed = trimmed.substring(first + 1, lastFence).trim();
            }
        }

        int start = trimmed.indexOf('{');
        int end = trimmed.lastIndexOf('}');
        if (start >= 0 && end > start) {
            return trimmed.substring(start, end + 1);
        }
        return null;
    }

    private Long parseLong(JsonNode node) {
        if (node == null || node.isNull()) {
            return null;
        }
        if (node.isNumber()) {
            return node.longValue();
        }
        if (node.isTextual() && StringUtils.hasText(node.asText())) {
            try {
                return Long.parseLong(node.asText().trim());
            } catch (NumberFormatException ignored) {
                return null;
            }
        }
        return null;
    }

    private Double parseDouble(JsonNode node) {
        if (node == null || node.isNull()) {
            return null;
        }
        if (node.isNumber()) {
            return node.doubleValue();
        }
        if (node.isTextual() && StringUtils.hasText(node.asText())) {
            try {
                return Double.parseDouble(node.asText().trim());
            } catch (NumberFormatException ignored) {
                return null;
            }
        }
        return null;
    }

    private String textOrNull(JsonNode node) {
        return node != null && node.isTextual() ? node.asText() : null;
    }

    private RepairCategorySuggestionVo buildFailed(String message) {
        RepairCategorySuggestionVo result = new RepairCategorySuggestionVo();
        result.setSuccess(false);
        result.setMessage(message);
        return result;
    }

    /**
     * 解析后的图片载荷。
     */
    private static class ImagePayload {
        private final boolean success;
        private final String base64;
        private final String mimeType;
        private final String message;

        private ImagePayload(boolean success, String base64, String mimeType, String message) {
            this.success = success;
            this.base64 = base64;
            this.mimeType = mimeType;
            this.message = message;
        }

        private static ImagePayload ok(String base64, String mimeType) {
            return new ImagePayload(true, base64, mimeType, null);
        }

        private static ImagePayload failed(String message) {
            return new ImagePayload(false, null, null, message);
        }
    }

    /**
     * 视觉模型解析结果（内部使用）。
     */
    private static class VisionPick {
        private Long categoryId;
        private String reason;
        private Double confidence;
    }
}
