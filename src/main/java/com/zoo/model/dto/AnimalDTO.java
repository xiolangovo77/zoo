package com.zoo.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "动物新增/修改参数")
public class AnimalDTO {

    @Schema(description = "动物唯一标识，修改时必填")
    private Long id;

    @Schema(description = "动物名称 (如：东北虎)")
    private String name;

    @Schema(description = "科属分类 (如：哺乳纲 食肉目)")
    private String species;

    @Schema(description = "所在区域 ID (逻辑关联 zoo_zone 表)")
    private Integer zoneId;

    @Schema(description = "状态：1-正常展出, 0-休息/闭馆")
    private Integer status;

    @Schema(description = "喂食时间安排")
    private String feedingTime;

    @Schema(description = "科普简介 (AI 第一人称生成素材)")
    private String description;

    @Schema(description = "动物图鉴首图地址")
    private String imageUrl;
}

