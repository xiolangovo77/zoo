package com.zoo.model.entity;

import io.swagger.v3.oas.annotations.Hidden;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Schema(description = "演出及园区通知实体类")
public class ShowNotice {

    @Schema(description = "通知 ID")
    private Long id;

    @Schema(description = "通知标题")
    private String title;

    @Schema(description = "通知正文")
    private String content;

    @Schema(description = "通知级别：1-普通，2-重要，3-紧急")
    private Integer level;

    @Schema(description = "关联节目编码（逻辑外键，可为空）")
    private String showCode;

    @Schema(description = "生效时间")
    private LocalDateTime startTime;

    @Schema(description = "失效时间（为空表示长期有效）")
    private LocalDateTime endTime;

    @Schema(description = "状态：0-禁用，1-启用")
    private Integer status;

    @Schema(description = "向量库同步状态：0-未同步, 1-已同步")
    private Integer syncStatus;

    @Hidden
    @Schema(description = "逻辑删除标志：0-未删除，1-已删除")
    private Integer isDeleted;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;
}

