package com.zoo.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.zoo.mapper.ShowNoticeMapper;
import com.zoo.model.dto.ShowNoticeDTO;
import com.zoo.model.dto.ShowNoticeQueryDTO;
import com.zoo.model.entity.ShowNotice;
import com.zoo.model.vo.ShowNoticeVO;
import com.zoo.result.PageResult;
import com.zoo.service.ShowNoticeService;
import jakarta.annotation.Resource;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ShowNoticeServiceImpl implements ShowNoticeService {

    @Resource
    private ShowNoticeMapper showNoticeMapper;

    @Override
    public void add(ShowNoticeDTO dto) {
        ShowNotice entity = new ShowNotice();
        BeanUtils.copyProperties(dto, entity);
        showNoticeMapper.insert(entity);
    }

    @Override
    public void deleteById(Long id) {
        showNoticeMapper.deleteById(id);
    }

    @Override
    public ShowNoticeVO getById(Long id) {
        ShowNotice entity = showNoticeMapper.selectById(id);
        if (entity == null) {
            return null;
        }
        ShowNoticeVO vo = new ShowNoticeVO();
        BeanUtils.copyProperties(entity, vo);
        return vo;
    }

    @Override
    public void update(ShowNoticeDTO dto) {
        ShowNotice entity = new ShowNotice();
        BeanUtils.copyProperties(dto, entity);
        showNoticeMapper.update(entity);
    }

    @Override
    public PageResult pageQuery(ShowNoticeQueryDTO queryDTO) {
        PageHelper.startPage(queryDTO.getPageNum(), queryDTO.getPageSize());
        ShowNotice condition = new ShowNotice();
        BeanUtils.copyProperties(queryDTO, condition);
        List<ShowNotice> list = showNoticeMapper.list(condition);
        PageInfo<ShowNotice> page = new PageInfo<>(list);
        List<ShowNoticeVO> voList = list.stream().map(item -> {
            ShowNoticeVO vo = new ShowNoticeVO();
            BeanUtils.copyProperties(item, vo);
            return vo;
        }).collect(Collectors.toList());
        return new PageResult(page.getTotal(), voList);
    }

    @Override
    public List<ShowNoticeVO> listActive(LocalDateTime now) {
        List<ShowNotice> list = showNoticeMapper.listActive(now);
        return list.stream().map(item -> {
            ShowNoticeVO vo = new ShowNoticeVO();
            BeanUtils.copyProperties(item, vo);
            return vo;
        }).collect(Collectors.toList());
    }
}

