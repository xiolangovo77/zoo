package com.zoo.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.zoo.mapper.KnowledgeDocMapper;
import com.zoo.model.dto.KnowledgeDocDTO;
import com.zoo.model.dto.KnowledgeDocQueryDTO;
import com.zoo.model.entity.KnowledgeDoc;
import com.zoo.model.vo.KnowledgeDocVO;
import com.zoo.result.PageResult;
import com.zoo.service.KnowledgeDocService;
import jakarta.annotation.Resource;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class KnowledgeDocServiceImpl implements KnowledgeDocService {

    @Resource
    private KnowledgeDocMapper knowledgeDocMapper;

    /**
     * 新增知识库文档
     */
    @Override
    public void add(KnowledgeDocDTO knowledgeDocDTO) {
        KnowledgeDoc knowledgeDoc = new KnowledgeDoc();
        BeanUtils.copyProperties(knowledgeDocDTO, knowledgeDoc);
        knowledgeDocMapper.insert(knowledgeDoc);
    }

    /**
     * 根据ID逻辑删除知识库文档
     */
    @Override
    public void deleteById(Long id) {
        knowledgeDocMapper.deleteById(id);
    }

    /**
     * 根据ID查询知识库文档详情
     */
    @Override
    public KnowledgeDocVO getById(Long id) {
        KnowledgeDoc knowledgeDoc = knowledgeDocMapper.selectById(id);
        if (knowledgeDoc == null) {
            return null;
        }
        KnowledgeDocVO vo = new KnowledgeDocVO();
        BeanUtils.copyProperties(knowledgeDoc, vo);
        return vo;
    }

    /**
     * 修改知识库文档
     */
    @Override
    public void update(KnowledgeDocDTO knowledgeDocDTO) {
        KnowledgeDoc knowledgeDoc = new KnowledgeDoc();
        BeanUtils.copyProperties(knowledgeDocDTO, knowledgeDoc);
        knowledgeDocMapper.update(knowledgeDoc);
    }

    /**
     * 分页查询知识库文档
     */
    @Override
    public PageResult pageQuery(KnowledgeDocQueryDTO queryDTO) {
        PageHelper.startPage(queryDTO.getPageNum(), queryDTO.getPageSize());
        KnowledgeDoc condition = new KnowledgeDoc();
        BeanUtils.copyProperties(queryDTO, condition);
        List<KnowledgeDoc> list = knowledgeDocMapper.list(condition);
        PageInfo<KnowledgeDoc> page = new PageInfo<>(list);
        return new PageResult(page.getTotal(), page.getList());
    }
}

