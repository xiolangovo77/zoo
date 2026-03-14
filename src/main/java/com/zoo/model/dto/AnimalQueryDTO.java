package com.zoo.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "动物分页查询参数")
public class AnimalQueryDTO {

    @Schema(description = "页码", defaultValue = "1")
    private Integer pageNum = 1;

    @Schema(description = "每页大小", defaultValue = "10")
    private Integer pageSize = 10;

    @Schema(description = "动物名称 (支持模糊查询)")
    private String name;

    @Schema(description = "科属分类 (支持模糊查询)")
    private String species;

    @Schema(description = "所在区域 ID (精确查询)")
    private Integer zoneId;

    @Schema(description = "状态：1-正常展出, 0-休息/闭馆 (精确查询)")
    private Integer status;
}

