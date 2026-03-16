package com.zoo.config;

import com.zoo.properties.AliModelProperties;
import com.zoo.properties.AliOssProperties;
import com.zoo.utils.AliOssUtil;
import com.zoo.utils.ImageRecognizeUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@Slf4j
public class AliModelConfiguration {
    @Bean
    @ConditionalOnMissingBean
    public ImageRecognizeUtil imageRecognizeUtil(AliModelProperties aliModelProperties){
        log.info("开始创建阿里云大模型工具类对象：{}",aliModelProperties);
        return new ImageRecognizeUtil(aliModelProperties.getApiKey(),
                aliModelProperties.getVisionModelName());
    }
}
