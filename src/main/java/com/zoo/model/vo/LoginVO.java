package com.zoo.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "登录成功返回信息")
public class LoginVO {

    @Schema(description = "管理员 ID")
    private Long id;

    @Schema(description = "头像 URL")
    private String avatarUrl;

    @Schema(description = "登录账号")
    private String username;

    @Schema(description = "真实姓名")
    private String realName;

    @Schema(description = "JWT 令牌")
    private String token;
}

