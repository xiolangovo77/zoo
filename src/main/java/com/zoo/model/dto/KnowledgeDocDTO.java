package com.zoo.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "知识库文档新增/修改参数")
public class KnowledgeDocDTO {

    @Schema(description = "文档 ID，修改时必填")
    private Long id;

    @Schema(description = "文档标题 (如：10月1日海豚表演时间更改)")
    private String title;

    @Schema(description = "具体的规则或通知文本")
    private String content;

    @Schema(description = "类型：1-表演时间, 2-紧急通知, 3-常驻规定")
    private Integer docType;

    @Schema(description = "向量库同步状态：0-未同步, 1-已同步")
    private Integer syncStatus;
}

