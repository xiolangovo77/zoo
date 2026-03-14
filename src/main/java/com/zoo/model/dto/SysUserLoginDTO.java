package com.zoo.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "管理员登录参数")
public class SysUserLoginDTO {

    @Schema(description = "登录账号")
    private String username;

    @Schema(description = "登录密码")
    private String password;
}

