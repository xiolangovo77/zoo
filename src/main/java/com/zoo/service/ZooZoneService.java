package com.zoo.service;

import com.github.pagehelper.PageInfo;
import com.zoo.model.dto.ZooZoneDTO;
import com.zoo.model.dto.ZooZoneQueryDTO;
import com.zoo.model.entity.ZooZone;
import com.zoo.model.vo.ZooZoneVO;
import com.zoo.result.PageResult;

import java.util.List;

public interface ZooZoneService {

    /**
     * 新增园区
     */
    void add(ZooZoneDTO zooZoneDTO);

    /**
     * 删除ById
     */
    void deleteById(Integer id);

    /**
     * 根据Id查询
     */
    ZooZoneVO getById(Integer id);

    /**
     * 更新
     */
    void update(ZooZoneDTO zooZoneDTO);

    /**
     * 分页查询
     */
    PageResult pageQuery(ZooZoneQueryDTO queryDTO);

    /**
     * 获取全部区域
     */
    List<ZooZone> list();


}
