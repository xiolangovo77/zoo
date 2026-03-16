package com.zoo.mapper;

import com.zoo.annotation.AutoFill;
import com.zoo.model.entity.Animal;
import com.zoo.model.enums.OperationType;
import com.zoo.model.vo.AnimalVO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface AnimalMapper {

    @AutoFill(OperationType.INSERT)
    // 新增
    void insert(Animal animal);

    // 逻辑删除
    void deleteById(Long id);

    // 根据 ID 查询
    Animal selectById(Long id);

    // 根据动物名字查询
    Animal selectByName(String name);

    @AutoFill(OperationType.UPDATE)
    // 更新
    void update(Animal animal);

    // 条件列表查询（配合 PageHelper 实现分页）
    List<Animal> list(Animal animal);

    // 条件列表查询并带区域名称（多表关联 zoo_zone，配合 PageHelper 分页）
    List<AnimalVO> listWithZooZoneName(Animal animal);

    // 统计指定区域下的动物数量（未逻辑删除）
    int countByZoneId(Integer zoneId);
}

