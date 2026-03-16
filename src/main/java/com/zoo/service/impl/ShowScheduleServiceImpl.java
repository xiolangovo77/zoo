package com.zoo.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.zoo.mapper.ShowScheduleMapper;
import com.zoo.model.dto.ShowScheduleDTO;
import com.zoo.model.dto.ShowScheduleQueryDTO;
import com.zoo.model.entity.ShowSchedule;
import com.zoo.model.vo.ShowScheduleVO;
import com.zoo.service.ai.RagVectorService;
import com.zoo.result.PageResult;
import com.zoo.service.ShowScheduleService;
import jakarta.annotation.Resource;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ShowScheduleServiceImpl implements ShowScheduleService {

    private static final int SYNC_STATUS_UNSYNCED = 0;
    private static final String SOURCE = "show_schedule";

    @Resource
    private ShowScheduleMapper showScheduleMapper;

    @Resource
    private RagVectorService ragVectorService;

    @Override
    public void add(ShowScheduleDTO dto) {
        ShowSchedule entity = new ShowSchedule();
        BeanUtils.copyProperties(dto, entity);
        entity.setSyncStatus(SYNC_STATUS_UNSYNCED);
        showScheduleMapper.insert(entity);
    }

    @Override
    public void deleteById(Long id) {
        showScheduleMapper.deleteById(id);
        ragVectorService.deleteBySourceAndId(SOURCE, id);
    }

    @Override
    public ShowScheduleVO getById(Long id) {
        ShowSchedule entity = showScheduleMapper.selectById(id);
        if (entity == null) {
            return null;
        }
        ShowScheduleVO vo = new ShowScheduleVO();
        BeanUtils.copyProperties(entity, vo);
        return vo;
    }

    @Override
    public void update(ShowScheduleDTO dto) {
        if (dto.getId() != null) {
            ragVectorService.deleteBySourceAndId(SOURCE, dto.getId());
        }
        ShowSchedule entity = new ShowSchedule();
        BeanUtils.copyProperties(dto, entity);
        entity.setSyncStatus(SYNC_STATUS_UNSYNCED);
        showScheduleMapper.update(entity);
    }

    @Override
    public PageResult pageQuery(ShowScheduleQueryDTO queryDTO) {
        PageHelper.startPage(queryDTO.getPageNum(), queryDTO.getPageSize());
        ShowSchedule condition = new ShowSchedule();
        BeanUtils.copyProperties(queryDTO, condition);
        List<ShowSchedule> list = showScheduleMapper.list(condition);
        PageInfo<ShowSchedule> page = new PageInfo<>(list);
        List<ShowScheduleVO> voList = list.stream().map(item -> {
            ShowScheduleVO vo = new ShowScheduleVO();
            BeanUtils.copyProperties(item, vo);
            return vo;
        }).collect(Collectors.toList());
        return new PageResult(page.getTotal(), voList);
    }

    @Override
    public List<ShowScheduleVO> listByDate(LocalDate date) {
        List<ShowSchedule> list = showScheduleMapper.listByDate(date);
        return list.stream().map(item -> {
            ShowScheduleVO vo = new ShowScheduleVO();
            BeanUtils.copyProperties(item, vo);
            return vo;
        }).collect(Collectors.toList());
    }
}

