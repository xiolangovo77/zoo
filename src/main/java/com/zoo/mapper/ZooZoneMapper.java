package com.zoo.mapper;

import com.zoo.annotation.AutoFill;
import com.zoo.model.dto.ZooZoneQueryDTO;
import com.zoo.model.entity.ZooZone;
import com.zoo.model.enums.OperationType;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface ZooZoneMapper {

    @AutoFill(OperationType.INSERT)
    // 新增
    void insert(ZooZone zooZone);

    // 逻辑删除
    void deleteById(Integer id);

    // 根据 ID 查询
    ZooZone selectById(Integer id);

    @AutoFill(OperationType.UPDATE)
    // 更新
    void update(ZooZone zooZone);

    // 条件列表查询（配合 PageHelper 实现分页）
    List<ZooZone> list(ZooZoneQueryDTO queryDTO);
}
