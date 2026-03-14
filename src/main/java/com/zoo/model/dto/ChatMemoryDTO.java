package com.zoo.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "会话记忆入参 DTO")
public class ChatMemoryDTO {

    @Schema(description = "对应 LangChain4j 的 @MemoryId (通常是游客 ID)")
    private String sessionId;

    @Schema(description = "角色：USER (游客) 或 ASSISTANT (AI)")
    private String role;

    @Schema(description = "对话内容")
    private String content;
}

