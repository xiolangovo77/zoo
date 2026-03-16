package com.zoo.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;

@Data
@Schema(description = "演出日程查询 DTO")
public class ShowScheduleQueryDTO {

    @Schema(description = "页码")
    private Integer pageNum = 1;

    @Schema(description = "每页数量")
    private Integer pageSize = 10;

    @Schema(description = "节目编码")
    private String showCode;

    @Schema(description = "节目名称（模糊查询）")
    private String showName;

    @Schema(description = "演出日期")
    private LocalDate showDate;

    @Schema(description = "状态：0-正常，1-取消，2-调整")
    private Integer status;

    @Schema(description = "向量库同步状态：0-未同步, 1-已同步（精确查询）")
    private Integer syncStatus;
}

