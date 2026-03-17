package com.zoo.controller.ai;

import com.zoo.ai.AiCodeHelperService;
import com.zoo.result.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import reactor.core.publisher.Flux;

import java.nio.charset.StandardCharsets;

@RestController
@RequestMapping("/ai")
@Slf4j
@Tag(name = "AI接口")
public class AiController {

    @Resource
    private AiCodeHelperService aiCodeHelperService;
    /**
     * 获取动物科普
     *
     */
    @GetMapping(value = "/animal", produces = MediaType.TEXT_EVENT_STREAM_VALUE + ";charset=UTF-8")
    @Operation(summary = "获取动物科普")
    public SseEmitter chatWithAnimal(String animal) {
        log.info("正在获取科普的动物是: {}", animal);
        // 0L 表示连接永不超时，完全交给 AI 流来决定何时结束
        SseEmitter emitter = new SseEmitter(0L);
        aiCodeHelperService.chatWithAnimal(animal).subscribe(
                chunk -> {
                    try {
                        // 【核心破局点】：不给任何框架篡改编码的机会！
                        // 提前将中文锁死成 UTF-8 字节数组，直接通过底层 Socket 推送
                        emitter.send(chunk.getBytes(StandardCharsets.UTF_8));
                    } catch (Exception e) {
                        log.error("SSE 数据推送异常", e);
                        emitter.completeWithError(e);
                    }
                },
                error -> {
                    log.error("AI 流生成异常", error);
                    emitter.completeWithError(error);
                },
                () -> emitter.complete() // 正常结束流
        );

        return emitter;
    }

    @GetMapping("/chat")
    public Result<String> chatWithAI(int userId, String message) {
        log.info("用户{}的问题是: {}",userId, message);
        return Result.success(aiCodeHelperService.chatWithAI(userId,message));
    }
}
