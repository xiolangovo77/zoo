package com.zoo.model.entity;

import io.swagger.v3.oas.annotations.Hidden;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Schema(description = "园区区域实体类")
public class ZooZone {

    @Schema(description = "区域 ID")
    private Integer id;

    @Schema(description = "区域名称 (如：猛兽区、极地馆)")
    private String zoneName;

    @Schema(description = "区域中心真实经度")
    private BigDecimal longitude;

    @Schema(description = "区域中心真实纬度")
    private BigDecimal latitude;

    @Hidden // 逻辑删除字段通常不在接口层面暴露给前端
    @Schema(description = "逻辑删除标志：0-未删除，1-已删除")
    private Integer isDeleted;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;
}