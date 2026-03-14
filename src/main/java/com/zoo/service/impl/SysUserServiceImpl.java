package com.zoo.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.zoo.mapper.SysUserMapper;
import com.zoo.model.dto.SysUserDTO;
import com.zoo.model.dto.SysUserQueryDTO;
import com.zoo.model.entity.SysUser;
import com.zoo.model.vo.SysUserVO;
import com.zoo.result.PageResult;
import com.zoo.service.SysUserService;
import jakarta.annotation.Resource;
import org.springframework.beans.BeanUtils;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SysUserServiceImpl implements SysUserService {

    @Resource
    private SysUserMapper sysUserMapper;

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Override
    public void add(SysUserDTO dto) {
        SysUser entity = new SysUser();
        BeanUtils.copyProperties(dto, entity);
        // 密码加密存储
        entity.setPassword(passwordEncoder.encode(dto.getPassword()));
        sysUserMapper.insert(entity);
    }

    @Override
    public void deleteById(Long id) {
        sysUserMapper.deleteById(id);
    }

    @Override
    public SysUserVO getById(Long id) {
        SysUser entity = sysUserMapper.selectById(id);
        if (entity == null) {
            return null;
        }
        SysUserVO vo = new SysUserVO();
        BeanUtils.copyProperties(entity, vo);
        return vo;
    }

    @Override
    public void update(SysUserDTO dto) {
        SysUser entity = new SysUser();
        BeanUtils.copyProperties(dto, entity);
        // 如果传入了密码，则重新加密后更新；否则不更新密码，在 XML 中通过动态 SQL 控制
        if (dto.getPassword() != null && !dto.getPassword().isEmpty()) {
            entity.setPassword(passwordEncoder.encode(dto.getPassword()));
        } else {
            entity.setPassword(null);
        }
        sysUserMapper.update(entity);
    }

    @Override
    public void enable(Long id) {
        sysUserMapper.updateStatus(id, 1);
    }

    @Override
    public void disable(Long id) {
        sysUserMapper.updateStatus(id, 0);
    }

    @Override
    public PageResult pageQuery(SysUserQueryDTO queryDTO) {
        PageHelper.startPage(queryDTO.getPageNum(), queryDTO.getPageSize());
        SysUser condition = new SysUser();
        BeanUtils.copyProperties(queryDTO, condition);
        List<SysUser> list = sysUserMapper.list(condition);
        PageInfo<SysUser> page = new PageInfo<>(list);
        return new PageResult(page.getTotal(), page.getList());
    }
}

