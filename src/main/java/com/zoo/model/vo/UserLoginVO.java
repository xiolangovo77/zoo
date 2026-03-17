package com.zoo.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "用户微信登录成功返回信息")
public class UserLoginVO {

    @Schema(description = "用户 ID")
    private Long id;

    @Schema(description = "微信 OpenID")
    private String openid;

    @Schema(description = "JWT 令牌")
    private String token;
}
