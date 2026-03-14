package com.zoo.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class ZooZoneDTO {
    @Schema(description = "区域 ID")
    private Integer id;

    @Schema(description = "区域名称 (如：猛兽区、极地馆)")
    private String zoneName;

    @Schema(description = "区域中心真实经度")
    private BigDecimal longitude;

    @Schema(description = "区域中心真实纬度")
    private BigDecimal latitude;
}
