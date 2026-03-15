package com.zoo.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.zoo.mapper.AnimalMapper;
import com.zoo.model.dto.AnimalDTO;
import com.zoo.model.dto.AnimalQueryDTO;
import com.zoo.model.entity.Animal;
import com.zoo.model.vo.AnimalVO;
import com.zoo.result.PageResult;
import com.zoo.service.AnimalService;
import jakarta.annotation.Resource;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AnimalServiceImpl implements AnimalService {

    @Resource
    private AnimalMapper animalMapper;

    /**
     * 新增动物
     */
    @Override
    public void add(AnimalDTO animalDTO) {
        Animal animal = new Animal();
        BeanUtils.copyProperties(animalDTO, animal);
        animalMapper.insert(animal);
    }

    /**
     * 根据ID逻辑删除动物
     */
    @Override
    public void deleteById(Long id) {
        animalMapper.deleteById(id);
    }

    /**
     * 根据ID查询动物详情
     */
    @Override
    public AnimalVO getById(Long id) {
        Animal animal = animalMapper.selectById(id);
        if (animal == null) {
            return null;
        }
        AnimalVO animalVO = new AnimalVO();
        BeanUtils.copyProperties(animal, animalVO);
        return animalVO;
    }

    /**
     * 修改动物
     */
    @Override
    public void update(AnimalDTO animalDTO) {
        Animal animal = new Animal();
        BeanUtils.copyProperties(animalDTO, animal);
        animalMapper.update(animal);
    }

    /**
     * 分页查询动物（返回 AnimalVO 列表，含区域名称）
     */
    @Override
    public PageResult pageQuery(AnimalQueryDTO queryDTO) {
        PageHelper.startPage(queryDTO.getPageNum(), queryDTO.getPageSize());
        Animal condition = new Animal();
        BeanUtils.copyProperties(queryDTO, condition);
        List<AnimalVO> list = animalMapper.listWithZooZoneName(condition);
        PageInfo<AnimalVO> page = new PageInfo<>(list);
        return new PageResult(page.getTotal(), page.getList());
    }
}

