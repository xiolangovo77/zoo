package com.zoo.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.zoo.mapper.ShowNoticeMapper;
import com.zoo.model.dto.ShowNoticeDTO;
import com.zoo.model.dto.ShowNoticeQueryDTO;
import com.zoo.model.entity.ShowNotice;
import com.zoo.model.vo.ShowNoticeVO;
import com.zoo.service.ai.RagVectorService;
import com.zoo.result.PageResult;
import com.zoo.service.ShowNoticeService;
import jakarta.annotation.Resource;
import org.springframework.beans.BeanUtils;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ShowNoticeServiceImpl implements ShowNoticeService {

    private static final int SYNC_STATUS_UNSYNCED = 0;
    private static final String SOURCE = "show_notice";

    @Resource
    private ShowNoticeMapper showNoticeMapper;

    @Resource
    private RagVectorService ragVectorService;

    @Override
    @Caching(evict = {
            @CacheEvict(cacheNames = "showNoticeActive", allEntries = true)
    })
    public void add(ShowNoticeDTO dto) {
        ShowNotice entity = new ShowNotice();
        BeanUtils.copyProperties(dto, entity);
        entity.setSyncStatus(SYNC_STATUS_UNSYNCED);
        showNoticeMapper.insert(entity);
    }

    @Override
    @Caching(evict = {
            @CacheEvict(cacheNames = "showNoticeActive", allEntries = true)
    })
    public void deleteById(Long id) {
        showNoticeMapper.deleteById(id);
        ragVectorService.deleteBySourceAndId(SOURCE, id);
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
    @Caching(evict = {
            @CacheEvict(cacheNames = "showNoticeActive", allEntries = true)
    })
    public void update(ShowNoticeDTO dto) {
        if (dto.getId() != null) {
            ragVectorService.deleteBySourceAndId(SOURCE, dto.getId());
        }
        ShowNotice entity = new ShowNotice();
        BeanUtils.copyProperties(dto, entity);
        entity.setSyncStatus(SYNC_STATUS_UNSYNCED);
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
    @Cacheable(
            cacheNames = "showNoticeActive",
            key = "#limit == null ? 5 : (#limit == -1 ? -1 : (#limit <= 0 ? 5 : (#limit > 50 ? 50 : #limit)))"
    )
    public List<ShowNoticeVO> listActive(Integer limit) {
        Integer normalizedLimit;
        if (limit == null) {
            normalizedLimit = 5;
        } else if (limit == -1) {
            normalizedLimit = -1;
        } else if (limit <= 0) {
            normalizedLimit = 5;
        } else {
            normalizedLimit = Math.min(limit, 50);
        }

        LocalDateTime now = LocalDateTime.now();
        Integer mapperLimit = normalizedLimit == -1 ? null : normalizedLimit;
        List<ShowNotice> list = showNoticeMapper.listLatestActive(now, mapperLimit);
        return list.stream().map(item -> {
            ShowNoticeVO vo = new ShowNoticeVO();
            BeanUtils.copyProperties(item, vo);
            return vo;
        }).collect(Collectors.toList());
    }
}

