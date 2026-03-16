package com.zoo.service;

import com.zoo.model.dto.ShowNoticeDTO;
import com.zoo.model.dto.ShowNoticeQueryDTO;
import com.zoo.model.vo.ShowNoticeVO;
import com.zoo.result.PageResult;

import java.time.LocalDateTime;
import java.util.List;

public interface ShowNoticeService {

    void add(ShowNoticeDTO dto);

    void deleteById(Long id);

    ShowNoticeVO getById(Long id);

    void update(ShowNoticeDTO dto);

    PageResult pageQuery(ShowNoticeQueryDTO queryDTO);

    List<ShowNoticeVO> listActive(LocalDateTime now);
}

