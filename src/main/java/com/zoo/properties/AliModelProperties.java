package com.zoo.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "zoo.alimodel")
@Data
public class AliModelProperties {
    private String apiKey;
    private String visionModelName;
}
