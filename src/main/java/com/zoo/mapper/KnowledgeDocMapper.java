package com.zoo.mapper;

import com.zoo.annotation.AutoFill;
import com.zoo.model.entity.KnowledgeDoc;
import com.zoo.model.enums.OperationType;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface KnowledgeDocMapper {

    @AutoFill(OperationType.INSERT)
    // 新增
    void insert(KnowledgeDoc knowledgeDoc);

    // 逻辑删除
    void deleteById(Long id);

    // 根据 ID 查询
    KnowledgeDoc selectById(Long id);

    @AutoFill(OperationType.UPDATE)
    // 更新
    void update(KnowledgeDoc knowledgeDoc);

    // 条件列表查询（配合 PageHelper 实现分页）
    List<KnowledgeDoc> list(KnowledgeDoc knowledgeDoc);
}

