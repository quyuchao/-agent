package com.qyc.qaiagent.rag;

import jakarta.annotation.Resource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.document.Document;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.vectorstore.SimpleVectorStore;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class GKAppVectorStoreConfig {

    private static final Logger log = LoggerFactory.getLogger(GKAppVectorStoreConfig.class);

    @Resource
    private GKAppDocumentLoader GKAppDocumentLoader;

    @Resource
    private MyTokenTextSplitter myTokenTextSplitter;

    @Resource
    private MyKeywordEnricher myKeywordEnricher;

    @Bean
    VectorStore gkAppVectorStore(EmbeddingModel dashscopeEmbeddingModel) {
        log.info("Initializing vector store...");
        SimpleVectorStore simpleVectorStore = SimpleVectorStore.builder(dashscopeEmbeddingModel).build();
        
        // 在后台线程中异步加载文档，避免阻塞应用启动
        Thread loadThread = new Thread(() -> {
            try {
                log.info("Starting async document loading...");
                // 加载文档
                List<Document> documentList = GKAppDocumentLoader.loadMarkdowns();
                log.info("Loaded {} documents", documentList.size());
                
                // 自动补充关键词元信息
                List<Document> enrichedDocuments = myKeywordEnricher.enrichDocuments(documentList);
                log.info("Enriched {} documents with keywords", enrichedDocuments.size());
                
                // 添加到向量存储
                simpleVectorStore.add(enrichedDocuments);
                log.info("Vector store initialized with {} documents", enrichedDocuments.size());

                log.info("Vector store ready flag set to true");
            } catch (Exception e) {
                log.error("Failed to load documents into vector store", e);
            }
        }, "vector-store-doc-loader");
        
        loadThread.setDaemon(true);
        loadThread.start();
        
        return simpleVectorStore;
    }
}
