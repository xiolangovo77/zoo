package com.zoo.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "zoo.qdrant")
public class QdrantProperties {

    private String host;
    private int port;
    private int restPort;
    private String collectionName;
    private int vectorSize;
}
