package com.zoo.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "系统管理员账号新增/修改参数")
public class SysUserDTO {

    @Schema(description = "管理员 ID，修改时必填")
    private Long id;

    @Schema(description = "登录账号")
    private String username;

    @Schema(description = "登录密码 (明文入参，服务内使用 BCrypt 加密)")
    private String password;

    @Schema(description = "真实姓名")
    private String realName;

    @Schema(description = "联系手机号")
    private String phone;

    @Schema(description = "管理员头像")
    private String avatarUrl;

    @Schema(description = "账号状态：1-正常启用, 0-停用/锁定")
    private Integer status;
}

