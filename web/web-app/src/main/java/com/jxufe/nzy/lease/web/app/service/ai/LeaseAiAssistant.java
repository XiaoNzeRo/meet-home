package com.jxufe.nzy.lease.web.app.service.ai;

import dev.langchain4j.service.MemoryId;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;
import dev.langchain4j.service.spring.AiService;
import reactor.core.publisher.Flux;

@AiService
public interface LeaseAiAssistant {

    /**
     * 与 LLM 对话的接口
     * @param memoryId 会话 id
     * @param userMessage 用户 prompt
     * @param userId 用户 id
     * @return LLM 的回答
     */
    @SystemMessage(fromResource = "system.txt")
    Flux<String> chat(@MemoryId String memoryId,
                      @UserMessage String userMessage,
                      @V("userId") String userId);

}
