package com.zoo.service;

import com.zoo.model.dto.ShowScheduleDTO;
import com.zoo.model.dto.ShowScheduleQueryDTO;
import com.zoo.model.vo.ShowScheduleVO;
import com.zoo.result.PageResult;

import java.time.LocalDate;
import java.util.List;

public interface ShowScheduleService {

    void add(ShowScheduleDTO dto);

    void deleteById(Long id);

    ShowScheduleVO getById(Long id);

    void update(ShowScheduleDTO dto);

    PageResult pageQuery(ShowScheduleQueryDTO queryDTO);

    List<ShowScheduleVO> listByDate(LocalDate date);
}

