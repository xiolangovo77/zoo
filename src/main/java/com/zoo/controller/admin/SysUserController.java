package com.zoo.controller.admin;

import com.zoo.model.dto.SysUserDTO;
import com.zoo.model.dto.SysUserLoginDTO;
import com.zoo.model.dto.SysUserQueryDTO;
import com.zoo.model.vo.LoginVO;
import com.zoo.model.vo.SysUserVO;
import com.zoo.result.PageResult;
import com.zoo.result.Result;
import com.zoo.service.SysUserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Tag(name = "系统管理员账号管理")
@RestController
@RequestMapping("/admin/sys/user")
@Slf4j
public class SysUserController {

    @Autowired
    private SysUserService sysUserService;

    @Operation(summary = "新增管理员账号")
    @PostMapping
    public Result add(@RequestBody SysUserDTO dto) {
        log.info("新增管理员账号：{}", dto);
        sysUserService.add(dto);
        return Result.success();
    }

    @Operation(summary = "根据 ID 逻辑删除管理员账号")
    @DeleteMapping("/{id}")
    public Result delete(@PathVariable Long id) {
        log.info("删除管理员账号：{}", id);
        sysUserService.deleteById(id);
        return Result.success();
    }

    @Operation(summary = "根据 ID 查询管理员账号详情")
    @GetMapping("/{id}")
    public Result<SysUserVO> getById(@PathVariable Long id) {
        log.info("查询管理员账号详情：{}", id);
        SysUserVO vo = sysUserService.getById(id);
        return Result.success(vo);
    }

    @Operation(summary = "修改管理员账号信息")
    @PutMapping
    public Result update(@RequestBody SysUserDTO dto) {
        log.info("修改管理员账号：{}", dto);
        sysUserService.update(dto);
        return Result.success();
    }

    @Operation(summary = "启用管理员账号")
    @PutMapping("/{id}/enable")
    public Result enable(@PathVariable Long id) {
        log.info("启用管理员账号：{}", id);
        sysUserService.enable(id);
        return Result.success();
    }

    @Operation(summary = "封禁/停用管理员账号")
    @PutMapping("/{id}/disable")
    public Result disable(@PathVariable Long id) {
        log.info("停用管理员账号：{}", id);
        sysUserService.disable(id);
        return Result.success();
    }

    @Operation(summary = "分页查询管理员账号列表")
    @GetMapping("/page")
    public Result<PageResult> pageQuery(SysUserQueryDTO queryDTO) {
        log.info("管理员账号分页查询参数：{}", queryDTO);
        PageResult result = sysUserService.pageQuery(queryDTO);
        return Result.success(result);
    }

    @Operation(summary = "管理员登录")
    @PostMapping("/login")
    public Result<LoginVO> login(@RequestBody SysUserLoginDTO loginDTO) {
        log.info("管理员登录：{}", loginDTO.getUsername());
        LoginVO vo = sysUserService.login(loginDTO);
        return Result.success(vo);
    }

    @Operation(summary = "管理员退出登录")
    @PostMapping("/loginout")
    public Result logout() {
        // 目前采用前端删除 token 的方式退出，后续如需黑名单可以在此扩展
        log.info("管理员退出登录");
        return Result.success();
    }
}

