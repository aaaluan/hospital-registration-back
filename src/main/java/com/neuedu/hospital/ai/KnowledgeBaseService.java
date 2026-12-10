package com.neuedu.hospital.ai;

import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.document.loader.ClassPathDocumentLoader;
import dev.langchain4j.data.document.splitter.DocumentSplitters;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.EmbeddingStoreIngestor;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 知识库构建：把文档切块、向量化、写进 pgvector。
 *
 * <p>只应该在需要时手动触发（管理员接口），不要放在启动时自动跑：
 * 重复灌入会产生重复向量，检索结果里会出现重复片段。</p>
 */
@Service
public class KnowledgeBaseService {
    private final EmbeddingStore<TextSegment> embeddingStore;
    private final EmbeddingModel embeddingModel;
    public KnowledgeBaseService(EmbeddingStore<TextSegment> embeddingStore,EmbeddingModel embeddingModel){
        this.embeddingStore=embeddingStore;
        this.embeddingModel = embeddingModel;
    }
    /**
     * 重建知识库：先清空，再重新灌入 classpath:docs 下的所有文档。
     *
     * @return 读取到的文档数量
     */
    public  int rebuild(){
        // 先清空，避免重复灌入；这也是课件强调"文档变了就整体重建"的原因
        embeddingStore.removeAll();
        // 从 src/main/resources/docs 目录加载文档（支持 txt/md 等文本文件）
        List<Document> documents = ClassPathDocumentLoader.loadDocuments("docs");
        EmbeddingStoreIngestor.builder()
                .embeddingStore(embeddingStore)
                .embeddingModel(embeddingModel)
        // 每个分片最多 300 个 token，相邻分片重叠 100，避免一句话被硬切成两半
                .documentSplitter(DocumentSplitters.recursive(300,100))
                .build()
                .ingest(documents);
        return documents.size();
    }
}
