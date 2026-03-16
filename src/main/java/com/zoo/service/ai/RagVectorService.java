package com.zoo.service.ai;

import com.zoo.properties.QdrantProperties;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;

@Service
public class RagVectorService {

    private final QdrantProperties qdrantProperties;
    private final RestTemplate restTemplate = new RestTemplate();

    public RagVectorService(QdrantProperties qdrantProperties) {
        this.qdrantProperties = qdrantProperties;
    }

    /**
     * 从 Qdrant 向量库中删除指定来源 + 业务 ID 对应的向量。
     * <p>
     * 说明：单集合承载多张表时，必须使用 source + id 作为唯一定位条件，避免不同表主键重复导致误删。
     */
    public void deleteBySourceAndId(String source, Long id) {
        if (source == null || source.isBlank() || id == null) {
            return;
        }

        String base = "http://" + qdrantProperties.getHost() + ":" + qdrantProperties.getRestPort();
        String url = base + "/collections/" + qdrantProperties.getCollectionName() + "/points/delete";

        Map<String, Object> filter = Map.of(
                "must", List.of(
                        Map.of(
                                "key", "source",
                                "match", Map.of("value", source)
                        ),
                        Map.of(
                                "key", "id",
                                "match", Map.of("value", id)
                        )
                )
        );

        Map<String, Object> body = Map.of("filter", filter);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);

        restTemplate.exchange(url, HttpMethod.POST, entity, Map.class);
    }
}

