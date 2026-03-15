package com.zoo.rag;

import com.zoo.properties.QdrantProperties;
import dev.langchain4j.data.embedding.Embedding;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.store.embedding.EmbeddingMatch;
import dev.langchain4j.store.embedding.EmbeddingSearchRequest;
import dev.langchain4j.store.embedding.EmbeddingSearchResult;
import dev.langchain4j.store.embedding.EmbeddingStore;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 包装 QdrantEmbeddingStore：add() 委托给原 store；
 * search() 通过 Qdrant REST API 调用并显式传 with_vector: true，
 * 避免默认不返回向量导致 CosineSimilarity 收到 0 维向量报错。
 */
@Slf4j
public class QdrantWithVectorSearchStore implements EmbeddingStore<TextSegment> {

    private final EmbeddingStore<TextSegment> delegate;
    private final String baseUrl;
    private final String collectionName;
    private final RestTemplate restTemplate = new RestTemplate();

    public QdrantWithVectorSearchStore(EmbeddingStore<TextSegment> delegate, QdrantProperties props) {
        this.delegate = delegate;
        this.baseUrl = "http://" + props.getHost() + ":" + props.getRestPort();
        this.collectionName = props.getCollectionName();
    }

    @Override
    public String add(Embedding embedding) {
        return delegate.add(embedding);
    }

    @Override
    public String add(Embedding embedding, TextSegment segment) {
        return delegate.add(embedding, segment);
    }

    @Override
    public void add(String id, Embedding embedding) {
        delegate.add(id, embedding);
    }

    @Override
    public List<String> addAll(List<Embedding> embeddings) {
        return delegate.addAll(embeddings);
    }

    @Override
    public EmbeddingSearchResult<TextSegment> search(EmbeddingSearchRequest request) {
        Embedding queryEmbedding = request.queryEmbedding();
        float[] queryVector = queryEmbedding.vector();
        int limit = request.maxResults();
        Double minScore = request.minScore();

        List<Double> queryVectorList = new ArrayList<>(queryVector.length);
        for (float v : queryVector) {
            queryVectorList.add((double) v);
        }

        Map<String, Object> body = new java.util.HashMap<>(Map.of(
                "vector", queryVectorList,
                "limit", limit,
                "with_vector", true,
                "with_payload", true
        ));
        if (minScore != null) {
            body.put("score_threshold", minScore);
        }

        String url = baseUrl + "/collections/" + collectionName + "/points/search";
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        @SuppressWarnings("unchecked")
        Map<String, Object> response = restTemplate.postForObject(url, new HttpEntity<>(body, headers), Map.class);
        if (response == null || !response.containsKey("result")) {
            return new EmbeddingSearchResult<>(List.of());
        }

        @SuppressWarnings("unchecked")
        List<Map<String, Object>> result = (List<Map<String, Object>>) response.get("result");
        List<EmbeddingMatch<TextSegment>> matches = new ArrayList<>(result.size());
        for (Map<String, Object> point : result) {
            Object scoreObj = point.get("score");
            double score = scoreObj instanceof Number ? ((Number) scoreObj).doubleValue() : 0.0;
            @SuppressWarnings("unchecked")
            List<Number> vectorList = (List<Number>) point.get("vector");
            float[] vector = null;
            if (vectorList != null && !vectorList.isEmpty()) {
                vector = new float[vectorList.size()];
                for (int i = 0; i < vectorList.size(); i++) {
                    vector[i] = vectorList.get(i).floatValue();
                }
            }
            @SuppressWarnings("unchecked")
            Map<String, Object> payload = (Map<String, Object>) point.get("payload");
            // langchain4j QdrantEmbeddingStore 默认用 "text_segment" 存正文，不是 "text"/"content"
            String text = getPayloadText(payload, "text_segment", "text", "content");
            if (text == null || text.isBlank()) {
                text = "(no content)";
            }
            TextSegment segment = TextSegment.from(text);
            Embedding embedding = vector != null ? new Embedding(vector) : new Embedding(new float[0]);
            String pointId = point.get("id") != null ? String.valueOf(point.get("id")) : "";
            matches.add(new EmbeddingMatch<>(score, pointId, embedding, segment));
        }
        return new EmbeddingSearchResult<>(matches);
    }

    /** 从 payload 中按给定键顺序取第一个非空字符串（与 QdrantEmbeddingStore 默认 key 一致）。 */
    private static String getPayloadText(Map<String, Object> payload, String... keys) {
        if (payload == null) return "";
        for (String key : keys) {
            if (!payload.containsKey(key)) continue;
            Object v = payload.get(key);
            if (v == null) continue;
            String s = String.valueOf(v).trim();
            if (!s.isEmpty()) return s;
        }
        return "";
    }
}
