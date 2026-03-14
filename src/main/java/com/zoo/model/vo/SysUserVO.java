package com.zoo.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Schema(description = "系统管理员账号返回视图对象")
public class SysUserVO {

    @Schema(description = "管理员 ID")
    private Long id;

    @Schema(description = "登录账号")
    private String username;

    @Schema(description = "真实姓名")
    private String realName;

    @Schema(description = "联系手机号")
    private String phone;

    @Schema(description = "管理员头像")
    private String avatarUrl;

    @Schema(description = "账号状态：1-正常启用, 0-停用/锁定")
    private Integer status;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;
}

