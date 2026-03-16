package com.zoo.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "演出及园区通知查询 DTO")
public class ShowNoticeQueryDTO {

    @Schema(description = "页码")
    private Integer pageNum = 1;

    @Schema(description = "每页数量")
    private Integer pageSize = 10;

    @Schema(description = "通知标题（模糊查询）")
    private String title;

    @Schema(description = "通知级别：1-普通，2-重要，3-紧急")
    private Integer level;

    @Schema(description = "状态：0-禁用，1-启用")
    private Integer status;

    @Schema(description = "关联节目编码（逻辑外键，可为空）")
    private String showCode;

    @Schema(description = "向量库同步状态：0-未同步, 1-已同步（精确查询）")
    private Integer syncStatus;
}

