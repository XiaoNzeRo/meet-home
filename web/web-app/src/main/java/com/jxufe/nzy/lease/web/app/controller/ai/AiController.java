package com.jxufe.nzy.lease.web.app.controller.ai;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.jxufe.nzy.lease.common.login.LoginUser;
import com.jxufe.nzy.lease.common.login.LoginUserHolder;
import com.jxufe.nzy.lease.common.result.Result;
import com.jxufe.nzy.lease.web.app.service.RoomInfoService;
import com.jxufe.nzy.lease.web.app.service.RepairOrderService;
import com.jxufe.nzy.lease.web.app.service.ai.LeaseAiAssistant;
import com.jxufe.nzy.lease.web.app.service.ai.context.RepairAiContextStore;
import com.jxufe.nzy.lease.web.app.service.ai.RepairImageAnalyzeService;
import com.jxufe.nzy.lease.web.app.vo.ai.AiChatRequestVo;
import com.jxufe.nzy.lease.web.app.vo.ai.RepairCategorySuggestionVo;
import com.jxufe.nzy.lease.web.app.vo.ai.RepairImageSuggestRequestVo;
import com.jxufe.nzy.lease.web.app.vo.room.RoomItemVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@RestController
@RequestMapping("/app/ai")
@Tag(name = "AI中介")
@CrossOrigin(origins = "*") // 允许任何来源访问
public class AiController {

    private static final Pattern ROOM_ID_PATTERN =
            Pattern.compile("(?i)roomid\\s*[:：]?\\s*(\\d+)|房源编号\\s*(\\d+)");

    private static final int MAX_CARD_COUNT = 5;

    private LeaseAiAssistant leaseAiAssistant;
    private RoomInfoService roomInfoService;
    private RepairImageAnalyzeService repairImageAnalyzeService;
    private RepairAiContextStore repairAiContextStore;
    private RepairOrderService repairOrderService;
    private ObjectMapper objectMapper;

    public AiController(LeaseAiAssistant leaseAiAssistant,
                        RoomInfoService roomInfoService,
                        RepairImageAnalyzeService repairImageAnalyzeService,
                        RepairAiContextStore repairAiContextStore,
                        RepairOrderService repairOrderService,
                        ObjectMapper objectMapper) {
        this.leaseAiAssistant = leaseAiAssistant;
        this.roomInfoService = roomInfoService;
        this.repairImageAnalyzeService = repairImageAnalyzeService;
        this.repairAiContextStore = repairAiContextStore;
        this.repairOrderService = repairOrderService;
        this.objectMapper = objectMapper;
    }

    @PostMapping(value = "chat", produces = "text/html;charset=utf-8")
    @Operation(summary = "与AI中介对话")
    public Flux<String> chat(@RequestBody AiChatRequestVo req) {
        return leaseAiAssistant.chat(req.getMemoryId(),
                req.getMessage(),
                LoginUserHolder.get().getUserId().toString());
    }

    @PostMapping(value = "chatV2", produces = MediaType.APPLICATION_NDJSON_VALUE)
    @Operation(summary = "与AI中介对话（NDJSON事件流）")
    public Flux<String> chatV2(@RequestBody AiChatRequestVo req) {
        StringBuilder fullText = new StringBuilder();

        // 1) 处理图片识别（仅 repair 场景触发）
        String rawMessage = req.getMessage() == null ? "" : req.getMessage();
        boolean needImageAnalysis = hasImage(req) && isRepairScene(req.getScene());
        Long userId = LoginUserHolder.get().getUserId();
        if (needImageAnalysis) {    // 存入图片到内存
            validateImageFilename(req);
            repairAiContextStore.putImage(userId, req.getImageBase64(), req.getImageFilename());
        }
        RepairCategorySuggestionVo suggestion = needImageAnalysis
                ? repairImageAnalyzeService.analyze(req.getImageBase64(), req.getImageMimeType())
                : null;
        if (needImageAnalysis && suggestion != null) {  // 存入分析结果到内存
            repairAiContextStore.putCategorySuggestion(userId, suggestion);
        }
        String userMessage = needImageAnalysis
                ? buildMessageWithImageAnalysis(rawMessage, suggestion, userId)
                : rawMessage;

        // 2) 调用文本模型并流式返回
        Flux<String> deltaFlux = leaseAiAssistant.chat(req.getMemoryId(),
                        userMessage,
                        LoginUserHolder.get().getUserId().toString())
                .map(chunk -> {
                    fullText.append(chunk);
                    return toNdjsonLine(Map.of(
                            "type", "delta",
                            "content", chunk
                    ));
                });

        // 3) 若有识别结果，先返回建议事件（便于前端自动选中）
        Mono<String> suggestionMono = Mono.defer(() -> {
            if (suggestion == null) {
                return Mono.empty();
            }
            Map<String, Object> event = new HashMap<>();
            event.put("type", "repair_category_suggestion");
            event.put("data", suggestion);
            return Mono.just(toNdjsonLine(event));
        });

        Mono<String> roomCardsMono = Mono.fromSupplier(() -> {
            List<Long> roomIds = extractRoomIds(fullText.toString(), MAX_CARD_COUNT);
            List<RoomItemVo> rooms = roomInfoService.listRoomItemVoByIds(roomIds);
            Map<String, Object> event = new HashMap<>();
            event.put("type", "room_cards");
            event.put("rooms", rooms);
            return toNdjsonLine(event);
        });

        Mono<String> doneMono = Mono.fromSupplier(() -> toNdjsonLine(Map.of("type", "done")));

        return Flux.concat(suggestionMono, deltaFlux, roomCardsMono, doneMono);
    }

    @PostMapping("repair/imageSuggest")
    @Operation(summary = "报修图片识别类别（仅图像模型）")
    public Result<RepairCategorySuggestionVo> repairImageSuggest(@RequestBody RepairImageSuggestRequestVo req) {
        RepairCategorySuggestionVo suggestion = repairImageAnalyzeService
                .analyze(req.getImageBase64(), req.getImageMimeType());

        return Result.ok(suggestion);
    }

    @GetMapping("memoryId")
    @Operation(summary = "获取对话的 memoryId")
    public String getMemoryId() {
        LoginUser loginUser = LoginUserHolder.get();

        // memoryId: userid:userName:currentTime
        return loginUser.getUserId() + ":" +
                loginUser.getUsername() + ":" +
                LocalDateTime.now();
    }

    private List<Long> extractRoomIds(String text, int maxCount) {
        if (text == null || text.isBlank()) {
            return List.of();
        }
        Matcher matcher = ROOM_ID_PATTERN.matcher(text);
        LinkedHashSet<Long> ids = new LinkedHashSet<>();
        while (matcher.find() && ids.size() < maxCount) {
            String idStr = matcher.group(1) != null ? matcher.group(1) : matcher.group(2);
            if (idStr == null) {
                continue;
            }
            try {
                ids.add(Long.valueOf(idStr));
            } catch (NumberFormatException ignored) {
                // 跳过非法数字
            }
        }
        return new ArrayList<>(ids);
    }

    private String toNdjsonLine(Object event) {
        try {
            return objectMapper.writeValueAsString(event) + "\n";
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("NDJSON序列化失败", e);
        }
    }

    /**
     * 判断当前请求是否包含可用图片。
     */
    private boolean hasImage(AiChatRequestVo req) {
        return req != null && req.getImageBase64() != null && !req.getImageBase64().isBlank();
    }

    /**
     * 判断是否为报修场景。
     */
    private boolean isRepairScene(String scene) {
        return scene != null && "repair".equalsIgnoreCase(scene.trim());
    }

    /**
     * 报修场景下校验图片文件名。
     */
    private void validateImageFilename(AiChatRequestVo req) {
        if (req == null || req.getImageFilename() == null || req.getImageFilename().isBlank()) {
            throw new IllegalArgumentException("报修图片缺少原始文件名，请重新上传");
        }
    }

    /**
     * 将图片识别结果注入到用户消息中，供文本模型参考。
     * 注入块为可解析的 JSON，避免模型编造类别。
     */
    private String buildMessageWithImageAnalysis(String userMessage,
                                                 RepairCategorySuggestionVo suggestion,
                                                 Long userId) {
        if (suggestion == null) {
            return userMessage;
        }

        try {
            String json = objectMapper.writeValueAsString(suggestion);
            String leaseOptionsJson = objectMapper.writeValueAsString(
                    repairOrderService.listLeaseOptionsByUser(userId));
            StringBuilder sb = new StringBuilder();
            sb.append(userMessage == null ? "" : userMessage);
            sb.append("\n\n【RepairImageAnalysis】");
            sb.append(json);
            sb.append("【/RepairImageAnalysis】");
            sb.append("\n【RepairLeaseOptions】");
            sb.append(leaseOptionsJson);
            sb.append("【/RepairLeaseOptions】");
            return sb.toString();
        } catch (JsonProcessingException e) {
            // 若序列化失败，则仅返回原消息，避免阻断对话
            return userMessage;
        }
    }

}