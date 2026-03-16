package com.zoo.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.zoo.mapper.KnowledgeDocMapper;
import com.zoo.model.dto.KnowledgeDocDTO;
import com.zoo.model.dto.KnowledgeDocQueryDTO;
import com.zoo.model.entity.KnowledgeDoc;
import com.zoo.model.vo.KnowledgeDocVO;
import com.zoo.properties.QdrantProperties;
import com.zoo.result.PageResult;
import com.zoo.service.KnowledgeDocService;
import jakarta.annotation.Resource;
import org.springframework.beans.BeanUtils;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;

@Service
public class KnowledgeDocServiceImpl implements KnowledgeDocService {

    @Resource
    private KnowledgeDocMapper knowledgeDocMapper;

    @Resource
    private QdrantProperties qdrantProperties;

    private final RestTemplate restTemplate = new RestTemplate();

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
     * 根据ID逻辑删除知识库文档，并删除向量库中对应向量
     */
    @Override
    public void deleteById(Long id) {
        knowledgeDocMapper.deleteById(id);
        deleteVectorsByDocId(id);
    }

    /**
     * 从 Qdrant 向量库中删除指定文档 ID 对应的向量
     */
    private void deleteVectorsByDocId(Long id) {
        String base = "http://" + qdrantProperties.getHost() + ":" + qdrantProperties.getRestPort();
        String url = base + "/collections/" + qdrantProperties.getCollectionName() + "/points/delete";

        Map<String, Object> filter = Map.of(
                "must", List.of(
                        Map.of(
                                "key", "id",
                                "match", Map.of("value", id)
                        )
                )
        );

        Map<String, Object> body = Map.of("filter", filter);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);

        restTemplate.exchange(url, HttpMethod.POST, entity, Map.class);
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
        // 先删除向量库中旧数据对应的向量
        if (knowledgeDocDTO.getId() != null) {
            deleteVectorsByDocId(knowledgeDocDTO.getId());
        }

        // 更新数据库中的文档数据，并将 syncStatus 置为未同步（0），
        // 由定时任务重新将最新内容向量化写入 Qdrant
        KnowledgeDoc knowledgeDoc = new KnowledgeDoc();
        BeanUtils.copyProperties(knowledgeDocDTO, knowledgeDoc);
        knowledgeDoc.setSyncStatus(0);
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

