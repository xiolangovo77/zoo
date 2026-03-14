package com.zoo.mapper;

import com.zoo.annotation.AutoFill;
import com.zoo.model.entity.ChatMemory;
import com.zoo.model.enums.OperationType;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ChatMemoryMapper {

    @AutoFill(OperationType.INSERT)
    // 新增一条会话记录
    void insert(ChatMemory chatMemory);

    // 根据 sessionId 查询未删除的会话记录
    List<ChatMemory> listBySessionId(@Param("sessionId") String sessionId);

    @AutoFill(OperationType.UPDATE)
    // 根据 sessionId 逻辑清空会话记录
    void clearBySessionId(@Param("sessionId") String sessionId);
}

