package com.zoo.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "zoo.wechat")
@Data
public class WeChatProperties {

    private String appId; //小程序的appid
    private String appSecret; //小程序的秘钥

}
