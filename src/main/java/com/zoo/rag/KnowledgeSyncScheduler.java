package com.zoo.rag;

import com.zoo.mapper.KnowledgeDocMapper;
import com.zoo.model.entity.KnowledgeDoc;
import com.zoo.properties.QdrantProperties;
import dev.langchain4j.data.document.Metadata;
import dev.langchain4j.data.embedding.Embedding;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.model.output.Response;
import dev.langchain4j.store.embedding.EmbeddingStore;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 定时将 knowledge_doc 表中未同步（sync_status=0）的文档同步到 Qdrant 向量库，
 * 并将 sync_status 更新为 1。每分钟执行一次。
 * 若检测到 Qdrant 集合维度与当前 embedding 不一致（如期望 1536 实为 1024），
 * 会自动删除集合并按配置维度重建后重试一次。
 */
@Slf4j
@Component
public class KnowledgeSyncScheduler {

    private static final int SYNC_STATUS_UNSYNCED = 0;
    private static final int SYNC_STATUS_SYNCED = 1;
    private static final String VECTOR_DIMENSION_ERROR = "Vector dimension error";

    @Resource
    private KnowledgeDocMapper knowledgeDocMapper;

    @Resource
    private EmbeddingStore<TextSegment> embeddingStore;

    @Resource
    private EmbeddingModel embeddingModel;

    @Resource
    private QdrantProperties qdrantProperties;

    private final RestTemplate restTemplate = new RestTemplate();

    @Scheduled(fixedRate = 60_000)
    public void syncUnsyncedToQdrant() {
        syncUnsyncedToQdrantInternal(false);
    }

    private void syncUnsyncedToQdrantInternal(boolean isRetry) {
        KnowledgeDoc condition = new KnowledgeDoc();
        condition.setSyncStatus(SYNC_STATUS_UNSYNCED);
        List<KnowledgeDoc> list = knowledgeDocMapper.list(condition);
        if (list == null || list.isEmpty()) {
            return;
        }
        log.info("RAG sync: found {} unsynced knowledge_doc(s), syncing to Qdrant.", list.size());

        List<TextSegment> segments = new ArrayList<>();
        for (KnowledgeDoc doc : list) {
            String text = (doc.getTitle() != null ? doc.getTitle() : "") + "\n" + (doc.getContent() != null ? doc.getContent() : "");
            Metadata metadata = new Metadata();
            metadata.put("id", doc.getId());
            metadata.put("title", doc.getTitle());
            metadata.put("doc_type", doc.getDocType() != null ? doc.getDocType() : 0);
            segments.add(TextSegment.from(text, metadata));
        }

        try {
            for (TextSegment segment : segments) {
                Response<Embedding> response = embeddingModel.embed(segment);
                embeddingStore.add(response.content(), segment);
            }
        } catch (Exception e) {
            String msg = e.getMessage();
            Throwable cause = e.getCause();
            while (msg == null && cause != null) {
                msg = cause.getMessage();
                cause = cause.getCause();
            }
            if (msg != null && msg.contains(VECTOR_DIMENSION_ERROR) && !isRetry) {
                log.warn("RAG sync: Qdrant vector dimension mismatch ({}). Recreating collection with size {} and retrying.", msg, qdrantProperties.getVectorSize());
                recreateQdrantCollection();
                syncUnsyncedToQdrantInternal(true);
                return;
            }
            throw e;
        }

        for (KnowledgeDoc doc : list) {
            doc.setSyncStatus(SYNC_STATUS_SYNCED);
            knowledgeDocMapper.update(doc);
        }
        log.info("RAG sync: synced {} document(s) to Qdrant and updated sync_status.", list.size());
    }

    /** 删除当前集合并按 zoo.qdrant.vector-size 重新创建（与 embedding 模型一致）。 */
    private void recreateQdrantCollection() {
        String base = "http://" + qdrantProperties.getHost() + ":" + qdrantProperties.getRestPort();
        String name = qdrantProperties.getCollectionName();
        int size = qdrantProperties.getVectorSize();
        try {
            restTemplate.exchange(base + "/collections/" + name, HttpMethod.DELETE, null, Map.class);
            log.info("Deleted Qdrant collection {}", name);
        } catch (Exception e) {
            log.debug("Delete collection {}: {}", name, e.getMessage());
        }
        Map<String, Object> body = Map.of(
                "vectors", Map.of("size", size, "distance", "Cosine")
        );
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        restTemplate.exchange(base + "/collections/" + name, HttpMethod.PUT, new HttpEntity<>(body, headers), Map.class);
        log.info("Created Qdrant collection {} with vector size {}", name, size);
    }
}
