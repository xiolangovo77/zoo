package com.zoo.model.entity;

import io.swagger.v3.oas.annotations.Hidden;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Schema(description = "动物档案实体类")
public class Animal {

    @Schema(description = "动物唯一标识")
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

    @Hidden
    @Schema(description = "逻辑删除标志：0-未删除，1-已删除")
    private Integer isDeleted;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;
}

