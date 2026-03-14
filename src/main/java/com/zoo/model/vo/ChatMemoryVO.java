package com.zoo.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Schema(description = "会话记忆返回 VO")
public class ChatMemoryVO {

    @Schema(description = "记录 ID")
    private Long id;

    @Schema(description = "对应 LangChain4j 的 @MemoryId (通常是游客 ID)")
    private String sessionId;

    @Schema(description = "角色：USER (游客) 或 ASSISTANT (AI)")
    private String role;

    @Schema(description = "对话内容")
    private String content;

    @Schema(description = "交互时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;
}

