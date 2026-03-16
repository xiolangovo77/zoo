package com.zoo.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalTime;

@Data
@Schema(description = "演出日程展示 VO")
public class ShowScheduleVO {

    private Long id;

    private String showCode;

    private String showName;

    private LocalDate showDate;

    private LocalTime startTime;

    private LocalTime endTime;

    private Integer status;

    private Integer syncStatus;
}

