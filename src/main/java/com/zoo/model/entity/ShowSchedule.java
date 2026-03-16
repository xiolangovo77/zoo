package com.zoo.model.entity;

import io.swagger.v3.oas.annotations.Hidden;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Data
@Schema(description = "演出日程实体类")
public class ShowSchedule {

    @Schema(description = "日程 ID")
    private Long id;

    @Schema(description = "节目编码（逻辑外键，如 DOLPHIN_SHOW）")
    private String showCode;

    @Schema(description = "节目名称（如：海豚馆）")
    private String showName;

    @Schema(description = "演出日期")
    private LocalDate showDate;

    @Schema(description = "开始时间")
    private LocalTime startTime;

    @Schema(description = "结束时间")
    private LocalTime endTime;

    @Schema(description = "状态：0-正常，1-取消，2-调整")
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

