package com.zoo.service;

import com.zoo.model.dto.SysUserDTO;
import com.zoo.model.dto.SysUserLoginDTO;
import com.zoo.model.dto.SysUserQueryDTO;
import com.zoo.model.vo.LoginVO;
import com.zoo.model.vo.SysUserVO;
import com.zoo.result.PageResult;

public interface SysUserService {

    /**
     * 新增管理员账号（密码使用 BCrypt 加密）
     */
    void add(SysUserDTO dto);

    /**
     * 根据ID逻辑删除账号
     */
    void deleteById(Long id);

    /**
     * 根据ID查询账号详情
     */
    SysUserVO getById(Long id);

    /**
     * 修改账号信息（若传入密码则重新加密后更新）
     */
    void update(SysUserDTO dto);

    /**
     * 启用账号
     */
    void enable(Long id);

    /**
     * 封禁/停用账号
     */
    void disable(Long id);

    /**
     * 分页查询账号列表
     */
    PageResult pageQuery(SysUserQueryDTO queryDTO);

    /**
     * 管理员登录，返回登录信息和 token
     */
    LoginVO login(SysUserLoginDTO loginDTO);
}

