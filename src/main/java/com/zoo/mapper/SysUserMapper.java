package com.zoo.mapper;

import com.zoo.annotation.AutoFill;
import com.zoo.model.entity.SysUser;
import com.zoo.model.enums.OperationType;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface SysUserMapper {

    @AutoFill(OperationType.INSERT)
    // 新增
    void insert(SysUser sysUser);

    // 逻辑删除
    void deleteById(Long id);

    // 根据 ID 查询
    SysUser selectById(Long id);

    // 根据用户名查询
    SysUser selectByUsername(@Param("username") String username);

    @AutoFill(OperationType.UPDATE)
    // 更新
    void update(SysUser sysUser);

    // 修改账号状态
    void updateStatus(Long id, Integer status);

    // 条件列表查询（配合 PageHelper 实现分页）
    List<SysUser> list(SysUser sysUser);
}


