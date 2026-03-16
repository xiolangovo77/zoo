package com.zoo.utils;

import com.alibaba.dashscope.aigc.multimodalconversation.MultiModalConversation;
import com.alibaba.dashscope.aigc.multimodalconversation.MultiModalConversationParam;
import com.alibaba.dashscope.aigc.multimodalconversation.MultiModalConversationResult;
import com.alibaba.dashscope.common.MultiModalMessage;
import com.alibaba.dashscope.common.Role;
import com.alibaba.dashscope.exception.ApiException;
import com.alibaba.dashscope.exception.NoApiKeyException;
import com.alibaba.dashscope.exception.UploadFileException;
import com.alibaba.dashscope.utils.Constants;
import com.zoo.properties.AliModelProperties;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * 图片识别工具类：基于阿里云百炼多模态模型，传入图片地址和提问信息，返回识别结果文本。
 */
@Data
@AllArgsConstructor
@Slf4j
public class ImageRecognizeUtil {

    private String apiKey;
    private String VISION_MODEL;

    static {
        // 北京地域；弗吉尼亚：https://dashscope-us.aliyuncs.com/api/v1 ；新加坡：https://dashscope-intl.aliyuncs.com/api/v1
        Constants.baseHttpApiUrl = "https://dashscope.aliyuncs.com/api/v1";
    }

    /**
     * 根据图片地址和提问信息进行识别，返回模型回复的文本。
     */
    public String recognize(String imageUrl, String question)
            throws ApiException, NoApiKeyException, UploadFileException {
        if (apiKey == null || apiKey.isBlank()) {
            throw new NoApiKeyException();
        }

        MultiModalMessage userMessage = MultiModalMessage.builder()
                .role(Role.USER.getValue())
                .content(Arrays.asList(
                        Collections.singletonMap("image", imageUrl),
                        Collections.singletonMap("text", question)))
                .build();

        MultiModalConversationParam param = MultiModalConversationParam.builder()
                .apiKey(apiKey)
                .model(VISION_MODEL)
                .messages(Arrays.asList(userMessage))
                .build();

        MultiModalConversation conv = new MultiModalConversation();
        MultiModalConversationResult result = conv.call(param);

        List<Map<String, Object>> content = result.getOutput().getChoices().get(0).getMessage().getContent();
        if (content == null || content.isEmpty()) {
            return "";
        }
        String text = (String) content.get(0).get("text");
        return text != null ? text : "";
    }
}
