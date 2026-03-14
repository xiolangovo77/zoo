package com.zoo.service;

import com.zoo.model.dto.ChatMemoryDTO;
import com.zoo.model.vo.ChatMemoryVO;

import java.util.List;

public interface ChatMemoryService {

    /**
     * 保存一条会话消息
     */
    void saveMessage(ChatMemoryDTO dto);

    /**
     * 根据 sessionId 查询会话记录（未删除）
     */
    List<ChatMemoryVO> listBySessionId(String sessionId);

    /**
     * 根据 sessionId 逻辑清空会话记录
     */
    void clearBySessionId(String sessionId);
}

