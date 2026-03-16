package com.zoo.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Schema(description = "演出及园区通知展示 VO")
public class ShowNoticeVO {

    private Long id;

    private String title;

    private String content;

    private Integer level;

    private String showCode;

    private LocalDateTime startTime;

    private LocalDateTime endTime;

    private Integer status;
}

