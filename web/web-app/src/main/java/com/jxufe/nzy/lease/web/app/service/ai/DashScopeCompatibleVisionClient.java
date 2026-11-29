package com.jxufe.nzy.lease.web.app.service.ai;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.jxufe.nzy.lease.common.exception.LeaseException;
import com.jxufe.nzy.lease.common.result.ResultCodeEnum;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestTemplate;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * DashScope OpenAI-Compatible 接口客户端（图像理解）。
 * 说明：仅负责发起请求并返回模型原始内容，解析逻辑由上层处理。
 */
@Service
public class DashScopeCompatibleVisionClient {

    /**
     * 默认图片 MIME 类型。
     */
    private static final String DEFAULT_MIME = "image/jpeg";

    private final ObjectMapper objectMapper;

    private final RestTemplate restTemplate;

    /**
     * 兼容模式基础 URL，例如：https://dashscope.aliyuncs.com/compatible-mode/v1
     */
    @Value("${ai.vision.base-url}")
    private String baseUrl;

    /**
     * API Key（支持复用现有文本模型的 Key）。
     */
    @Value("${ai.vision.api-key}")
    private String apiKey;

    /**
     * 图像理解模型名称。
     */
    @Value("${ai.vision.model-name:qwen3-vl-flash}")
    private String modelName;

    public DashScopeCompatibleVisionClient(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
        this.restTemplate = new RestTemplate();
    }

    /**
     * 调用图像模型，返回原始文本内容（模型输出）。
     * @param prompt    文本提示词
     * @param base64    图片 Base64（不含 data: 前缀）
     * @param mimeType  图片 MIME 类型（为空则使用 image/jpeg）
     * @return 模型响应内容
     */
    public String callVisionModel(String prompt, String base64, String mimeType) {
        if (!StringUtils.hasText(apiKey)) {
            throw new LeaseException(ResultCodeEnum.SERVICE_ERROR.getCode(), "AI模型API Key未配置");
        }
        if (!StringUtils.hasText(baseUrl)) {
            throw new LeaseException(ResultCodeEnum.SERVICE_ERROR.getCode(), "AI模型Base URL未配置");
        }

        String resolvedMime = StringUtils.hasText(mimeType) ? mimeType : DEFAULT_MIME;
        String imageUrl = "data:" + resolvedMime + ";base64," + base64;

        // 构造 OpenAI-compatible 消息体：用户文本 + 图片
        Map<String, Object> textPart = new LinkedHashMap<>();
        textPart.put("type", "text");
        textPart.put("text", prompt);

        Map<String, Object> imagePart = new LinkedHashMap<>();
        imagePart.put("type", "image_url");
        imagePart.put("image_url", Map.of("url", imageUrl));

        Map<String, Object> userMessage = new LinkedHashMap<>();
        userMessage.put("role", "user");
        userMessage.put("content", List.of(textPart, imagePart));

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("model", modelName);
        payload.put("messages", List.of(userMessage));
        payload.put("temperature", 0.2);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(apiKey);
        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(payload, headers);

        String url = joinUrl(baseUrl, "/chat/completions");
        ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.POST, entity, String.class);
        if (!response.getStatusCode().is2xxSuccessful() || response.getBody() == null) {
            throw new LeaseException(ResultCodeEnum.SERVICE_ERROR.getCode(), "图像模型响应异常");
        }

        return extractContent(response.getBody());
    }

    /**
     * 从 OpenAI-compatible 响应中提取 content 字段。
     */
    private String extractContent(String json) {
        try {
            JsonNode root = objectMapper.readTree(json);
            JsonNode content = root.path("choices").path(0).path("message").path("content");
            return content.isTextual() ? content.asText() : content.toString();
        } catch (Exception e) {
            throw new LeaseException(ResultCodeEnum.SERVICE_ERROR.getCode(), "解析模型响应失败：" + e.getMessage());
        }
    }

    /**
     * 拼接 Base URL 与路径，确保只有一个斜杠。
     */
    private String joinUrl(String base, String path) {
        String normalizedBase = base.endsWith("/") ? base.substring(0, base.length() - 1) : base;
        String normalizedPath = path.startsWith("/") ? path : "/" + path;
        return normalizedBase + normalizedPath;
    }
}
