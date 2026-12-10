package com.neuedu.hospital.ai;

import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.memory.chat.ChatMemoryProvider;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.rag.content.retriever.ContentRetriever;
import dev.langchain4j.rag.content.retriever.EmbeddingStoreContentRetriever;
import dev.langchain4j.service.AiServices;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.pgvector.PgVectorEmbeddingStore;
import dev.langchain4j.store.memory.chat.ChatMemoryStore;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.sql.DataSource;

/**
 * AI 模块的装配。
 *
 * <p>ChatModel / EmbeddingModel 由 starter 根据 application.yml 自动创建，
 * 我们这里只装配"向量库、检索器、记忆、助手"四样东西。</p>
 */
@Configuration
public class AiConfig {
    /**
     * pgvector 向量库。
     *
     * <p>createTable(true)：表不存在时自动建；
     * 它还会自动执行 create extension vector，所以不用手动装扩展。
     * dimension 必须和向量模型输出一致，否则插入时报维度不匹配。</p>
     */
    @Bean
    public EmbeddingStore<TextSegment> embeddingStore(DataSource dataSource, EmbeddingModel embeddingModel ){
        return PgVectorEmbeddingStore.datasourceBuilder()
                .datasource(dataSource)
                .table("embedding_table")
                .dimension(embeddingModel.dimension())
                .createTable(true)
                .build();
    }
    /**
     * 检索器：RAG 的"检索"这一步。
     *
     * <p>用户提问时，先把问题向量化，再去向量库里找最相近的 5 段资料，
     * minScore 0.5 表示相似度太低的不要，避免把无关内容塞给大模型。</p>
     */
    @Bean
    public ContentRetriever contentRetriever(EmbeddingStore<TextSegment> embeddingStore,
                                             EmbeddingModel embeddingModel){
        return EmbeddingStoreContentRetriever.builder()
                .embeddingStore(embeddingStore)
                .embeddingModel(embeddingModel)
                .maxResults(5)
                .minScore(0.5)
                .build();
    }
    /**
     * 会话记忆：每个 memoryId 一个窗口，只保留最近 10 条消息。
     *
     * <p>窗口不能无限大：历史越长，每次请求的 token 越多，费用越高、响应越慢。</p>
     */
    @Bean
    public ChatMemoryProvider chatMemoryProvider(ChatMemoryStore chatMemoryStore){
        return memoryId -> MessageWindowChatMemory.builder()
                .id(memoryId)
                .maxMessages(10)
                .chatMemoryStore(chatMemoryStore)
                .build();
    }
    /**
     * 助手 Bean：把模型、记忆、检索器、系统提示词组装起来。
     */
    @Bean
    public ChatAssistant chatAssistant(ChatModel chatModel,
                                       ChatMemoryProvider chatMemoryProvider,
                                       ContentRetriever contentRetriever){
        return AiServices.builder(ChatAssistant.class)
                .chatModel(chatModel)
                .chatMemoryProvider(chatMemoryProvider)
                .contentRetriever(contentRetriever)
                .systemMessageProvider(memoryId -> """
                        你是医院挂号系统的智能导诊助手。
                                                职责：根据用户的症状描述，建议挂哪个科室；介绍挂号、退号、就诊流程。
                                                要求：回答简洁，控制在 150 字以内；不确定时提醒用户咨询医院服务台；
                                                不要编造医生姓名、排班和费用，具体号源以系统查询结果为准""")
                .build();
    }
}
