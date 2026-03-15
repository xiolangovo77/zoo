package com.zoo.service.impl;

import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.zoo.mapper.AnimalMapper;
import com.zoo.mapper.ZooZoneMapper;
import com.zoo.model.dto.ZooZoneDTO;
import com.zoo.model.dto.ZooZoneQueryDTO;
import com.zoo.model.entity.ZooZone;
import com.zoo.model.vo.ZooZoneVO;
import com.zoo.result.PageResult;
import com.zoo.service.ZooZoneService;
import jakarta.annotation.Resource;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ZooZoneServiceimpl implements ZooZoneService {
    @Resource
    private ZooZoneMapper zooZoneMapper;
    @Resource
    private AnimalMapper animalMapper;

    /**
     * 新增园区
     */
    @Override
    public void add(ZooZoneDTO zooZoneDTO) {
        ZooZone zooZone = new ZooZone();
        BeanUtils.copyProperties(zooZoneDTO, zooZone);
        zooZoneMapper.insert(zooZone);
    }

    /**
     * 删除ById（若该区域下还有动物则不允许删除）
     */
    @Override
    public void deleteById(Integer id) {
        int count = animalMapper.countByZoneId(id);
        if (count > 0) {
            throw new RuntimeException("该区域下还有 " + count + " 只动物，无法删除，请先移出或删除动物");
        }
        zooZoneMapper.deleteById(id);
    }

    /**
     * 根据Id查询
     */
    @Override
    public ZooZoneVO getById(Integer id) {
        ZooZone zooZone=zooZoneMapper.selectById(id);
        ZooZoneVO zooZoneVO = new ZooZoneVO();
        BeanUtils.copyProperties(zooZone, zooZoneVO);
        return zooZoneVO;
    }

    /**
     * 修改ById
     */
    @Override
    public void update(ZooZoneDTO zooZoneDTO) {
        ZooZone zooZone = new ZooZone();
        BeanUtils.copyProperties(zooZoneDTO, zooZone);
        zooZoneMapper.update(zooZone);
    }

    /**
     * 分页查询
     */
    @Override
    public PageResult pageQuery(ZooZoneQueryDTO zooZoneQueryDTO) {
        // 使用 PageHelper 开启分页 (传入页码和每页大小)
        PageHelper.startPage(zooZoneQueryDTO.getPageNum(), zooZoneQueryDTO.getPageSize());
        //下一条sql进行分页，自动加入limit关键字分页
        ZooZone zooZone = new ZooZone();
        BeanUtils.copyProperties(zooZoneQueryDTO, zooZone);
        List<ZooZone> list = zooZoneMapper.list(zooZone);
        // 用 PageInfo 包装，它能自动识别 list 是否为 Page 类型
        PageInfo<ZooZone> page = new PageInfo<>(list);
        return new PageResult(page.getTotal(), page.getList());
    }

    @Override
    public List<ZooZone> list() {
        ZooZone zooZone = new ZooZone();
        return zooZoneMapper.list(zooZone);
    }
}
