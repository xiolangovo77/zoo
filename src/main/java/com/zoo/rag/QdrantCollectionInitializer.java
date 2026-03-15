package com.zoo.rag;

import com.zoo.properties.QdrantProperties;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

/**
 * 启动时尝试创建 Qdrant 集合（向量维度 = zoo.qdrant.vector-size，与 Embedding 模型一致）。
 * 若集合已存在且维度正确则无操作；若已存在但维度不对（如 1536），需在 Qdrant 中删除该集合后重启，
 * 并执行：update knowledge_doc set sync_status = 0; 以便重新同步。
 */
@Slf4j
@Component
@ConditionalOnProperty(name = "zoo.qdrant.host")
public class QdrantCollectionInitializer {

    private final QdrantProperties qdrantProperties;
    private final RestTemplate restTemplate = new RestTemplate();

    public QdrantCollectionInitializer(QdrantProperties qdrantProperties) {
        this.qdrantProperties = qdrantProperties;
    }

    @PostConstruct
    public void ensureCollectionExists() {
        String base = "http://" + qdrantProperties.getHost() + ":" + qdrantProperties.getRestPort();
        String collectionName = qdrantProperties.getCollectionName();
        int vectorSize = qdrantProperties.getVectorSize();

        Map<String, Object> body = Map.of(
                "vectors", Map.of(
                        "size", vectorSize,
                        "distance", "Cosine"
                )
        );
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        try {
            restTemplate.exchange(
                    base + "/collections/" + collectionName,
                    HttpMethod.PUT,
                    new HttpEntity<>(body, headers),
                    Map.class
            );
            log.info("Created Qdrant collection {} with vector size {}", collectionName, vectorSize);
        } catch (HttpClientErrorException.Conflict e) {
            log.debug("Qdrant collection {} already exists", collectionName);
        } catch (HttpClientErrorException e) {
            if (e.getStatusCode().value() == 400 && e.getResponseBodyAsString().contains("already exists")) {
                log.warn("Qdrant collection {} exists with different vector size. Delete it (DELETE {}/collections/{}) then run: update knowledge_doc set sync_status = 0; and restart.",
                        collectionName, base, collectionName);
            } else {
                log.warn("Qdrant create collection failed: {}", e.getMessage());
            }
        } catch (Exception e) {
            log.warn("Could not ensure Qdrant collection {}: {}", collectionName, e.getMessage());
        }
    }
}
