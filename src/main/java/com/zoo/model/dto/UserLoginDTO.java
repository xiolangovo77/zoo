package com.zoo.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "用户微信登录参数")
public class UserLoginDTO {

    @Schema(description = "微信小程序登录时获取的 code（用于换取 openid）")
    private String code;
}
