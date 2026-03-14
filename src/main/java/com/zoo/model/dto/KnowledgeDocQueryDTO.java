package com.zoo.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "知识库文档分页查询参数")
public class KnowledgeDocQueryDTO {

    @Schema(description = "页码", defaultValue = "1")
    private Integer pageNum = 1;

    @Schema(description = "每页大小", defaultValue = "10")
    private Integer pageSize = 10;

    @Schema(description = "文档标题 (支持模糊查询)")
    private String title;

    @Schema(description = "类型：1-表演时间, 2-紧急通知, 3-常驻规定 (精确查询)")
    private Integer docType;

    @Schema(description = "向量库同步状态：0-未同步, 1-已同步 (精确查询)")
    private Integer syncStatus;
}

