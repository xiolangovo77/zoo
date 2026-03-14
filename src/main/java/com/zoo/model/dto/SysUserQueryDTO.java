package com.zoo.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "系统管理员账号分页查询参数")
public class SysUserQueryDTO {

    @Schema(description = "页码", defaultValue = "1")
    private Integer pageNum = 1;

    @Schema(description = "每页大小", defaultValue = "10")
    private Integer pageSize = 10;

    @Schema(description = "真实姓名 (支持模糊查询)")
    private String realName;

    @Schema(description = "手机号 (支持模糊查询)")
    private String phone;

    @Schema(description = "账号状态：1-正常启用, 0-停用/锁定 (精确查询)")
    private Integer status;
}

