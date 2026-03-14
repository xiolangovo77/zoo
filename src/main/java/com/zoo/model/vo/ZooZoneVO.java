package com.zoo.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class ZooZoneVO {

    @Schema(description = "区域 ID")
    private Integer id;

    @Schema(description = "区域名称 (如：猛兽区、极地馆)")
    private String zoneName;

    @Schema(description = "区域中心真实经度")
    private BigDecimal longitude;

    @Schema(description = "区域中心真实纬度")
    private BigDecimal latitude;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;
}