package com.zoo.model.entity;

import io.swagger.v3.oas.annotations.Hidden;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Schema(description = "RAG 知识库文档实体类")
public class KnowledgeDoc {

    @Schema(description = "文档 ID")
    private Long id;

    @Schema(description = "文档标题 (如：10月1日海豚表演时间更改)")
    private String title;

    @Schema(description = "具体的规则或通知文本")
    private String content;

    @Schema(description = "类型：1-园区规则, 2-动物科普, 3-常驻规定, 4-其他")
    private Integer docType;

    @Schema(description = "向量库同步状态：0-未同步, 1-已同步")
    private Integer syncStatus;

    @Hidden
    @Schema(description = "逻辑删除标志：0-未删除，1-已删除")
    private Integer isDeleted;

    @Schema(description = "录入时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;
}

