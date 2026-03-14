package com.zoo.model.entity;

import io.swagger.v3.oas.annotations.Hidden;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Schema(description = "AI 会话记忆实体类")
public class ChatMemory {

    @Schema(description = "记录 ID")
    private Long id;

    @Schema(description = "对应 LangChain4j 的 @MemoryId (通常是游客 ID)")
    private String sessionId;

    @Schema(description = "角色：USER (游客) 或 ASSISTANT (AI)")
    private String role;

    @Schema(description = "对话内容")
    private String content;

    @Hidden
    @Schema(description = "逻辑删除标志：0-未删除，1-已删除")
    private Integer isDeleted;

    @Schema(description = "交互时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;
}

