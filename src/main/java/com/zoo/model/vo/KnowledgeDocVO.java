package com.zoo.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Schema(description = "知识库文档返回视图对象")
public class KnowledgeDocVO {

    @Schema(description = "文档 ID")
    private Long id;

    @Schema(description = "文档标题 (如：10月1日海豚表演时间更改)")
    private String title;

    @Schema(description = "具体的规则或通知文本")
    private String content;

    @Schema(description = "类型：1-表演时间, 2-紧急通知, 3-常驻规定")
    private Integer docType;

    @Schema(description = "向量库同步状态：0-未同步, 1-已同步")
    private Integer syncStatus;

    @Schema(description = "录入时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;
}

