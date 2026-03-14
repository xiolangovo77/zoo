package com.zoo.service.impl;

import com.zoo.mapper.ChatMemoryMapper;
import com.zoo.model.dto.ChatMemoryDTO;
import com.zoo.model.entity.ChatMemory;
import com.zoo.model.vo.ChatMemoryVO;
import com.zoo.service.ChatMemoryService;
import jakarta.annotation.Resource;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class ChatMemoryServiceImpl implements ChatMemoryService {

    @Resource
    private ChatMemoryMapper chatMemoryMapper;

    @Override
    public void saveMessage(ChatMemoryDTO dto) {
        ChatMemory entity = new ChatMemory();
        BeanUtils.copyProperties(dto, entity);
        chatMemoryMapper.insert(entity);
    }

    @Override
    public List<ChatMemoryVO> listBySessionId(String sessionId) {
        List<ChatMemory> list = chatMemoryMapper.listBySessionId(sessionId);
        List<ChatMemoryVO> result = new ArrayList<>();
        for (ChatMemory item : list) {
            ChatMemoryVO vo = new ChatMemoryVO();
            BeanUtils.copyProperties(item, vo);
            result.add(vo);
        }
        return result;
    }

    @Override
    public void clearBySessionId(String sessionId) {
        chatMemoryMapper.clearBySessionId(sessionId);
    }
}

