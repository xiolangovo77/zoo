package com.zoo.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalTime;

@Data
@Schema(description = "演出日程提交 DTO")
public class ShowScheduleDTO {

    @Schema(description = "日程 ID，更新时必填")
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

    @Schema(description = "向量库同步状态：0-未同步, 1-已同步（一般无需前端传，后台改时会置为 0）")
    private Integer syncStatus;
}

