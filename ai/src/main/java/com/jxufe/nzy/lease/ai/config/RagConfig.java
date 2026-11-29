package com.jxufe.nzy.lease.ai.config;

import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.memory.chat.ChatMemoryProvider;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.rag.content.retriever.ContentRetriever;
import dev.langchain4j.rag.content.retriever.EmbeddingStoreContentRetriever;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.qdrant.QdrantEmbeddingStore;
import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@Data
public class RagConfig {

    // qdrant 所在服务器 ip
    @Value("${rag.qdrant.host}")
    private String host;

    // qdrant 端口
    @Value("${rag.qdrant.grpcPort}")
    private Integer port;

    // qdrant 容器名
    @Value("${rag.qdrant.collection}")
    private String collection;

    // 检索结果最小分数阈值
    @Value("${rag.retriever.minScore}")
    private Double minScore;

    // 检索结果最大候选个数
    @Value("${rag.retriever.maxResults}")
    private Integer maxResults;

    @Bean
    public EmbeddingStore<TextSegment> qdrantEmbeddingStore() {
        return QdrantEmbeddingStore.builder()
                .host(host)
                .port(port)
                .collectionName(collection)
                .build();
    }

    @Bean
    public ContentRetriever contentRetriever(EmbeddingStore<TextSegment> embeddingStore,
                                             EmbeddingModel embeddingModel) {

        return EmbeddingStoreContentRetriever.builder()
                .embeddingStore(embeddingStore)
                .embeddingModel(embeddingModel)
                .maxResults(maxResults)     // 候选数量
                .minScore(minScore)         // 相似度阈值
                .build();
    }

    @Bean
    public ChatMemoryProvider chatMemoryProvider() {
        return memoryId -> MessageWindowChatMemory.builder()
                .id(memoryId)
                .maxMessages(20) // 限制窗口大小：只记住最近的20条消息（10轮对话），防止Token消耗过大
                .build();
    }

}
