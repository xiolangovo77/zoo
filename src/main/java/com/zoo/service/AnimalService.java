package com.zoo.service;

import com.zoo.model.dto.AnimalDTO;
import com.zoo.model.dto.AnimalQueryDTO;
import com.zoo.model.vo.AnimalVO;
import com.zoo.result.PageResult;

public interface AnimalService {

    /**
     * 新增动物
     */
    void add(AnimalDTO animalDTO);

    /**
     * 根据ID逻辑删除动物
     */
    void deleteById(Long id);

    /**
     * 根据ID查询动物详情
     */
    AnimalVO getById(Long id);

    /**
     * 修改动物
     */
    void update(AnimalDTO animalDTO);

    /**
     * 分页查询动物
     */
    PageResult pageQuery(AnimalQueryDTO queryDTO);
}

