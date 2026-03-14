package com.zoo.service;

import com.zoo.model.dto.KnowledgeDocDTO;
import com.zoo.model.dto.KnowledgeDocQueryDTO;
import com.zoo.model.vo.KnowledgeDocVO;
import com.zoo.result.PageResult;

public interface KnowledgeDocService {

    /**
     * 新增知识库文档
     */
    void add(KnowledgeDocDTO knowledgeDocDTO);

    /**
     * 根据ID逻辑删除知识库文档
     */
    void deleteById(Long id);

    /**
     * 根据ID查询知识库文档详情
     */
    KnowledgeDocVO getById(Long id);

    /**
     * 修改知识库文档
     */
    void update(KnowledgeDocDTO knowledgeDocDTO);

    /**
     * 分页查询知识库文档
     */
    PageResult pageQuery(KnowledgeDocQueryDTO queryDTO);
}

