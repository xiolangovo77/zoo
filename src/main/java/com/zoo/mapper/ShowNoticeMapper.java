package com.zoo.mapper;

import com.zoo.annotation.AutoFill;
import com.zoo.model.entity.ShowNotice;
import com.zoo.model.enums.OperationType;
import org.apache.ibatis.annotations.Mapper;

import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface ShowNoticeMapper {

    @AutoFill(OperationType.INSERT)
    void insert(ShowNotice notice);

    void deleteById(Long id);

    ShowNotice selectById(Long id);

    @AutoFill(OperationType.UPDATE)
    void update(ShowNotice notice);

    List<ShowNotice> list(ShowNotice condition);

    List<ShowNotice> listLatestActive(LocalDateTime now, Integer limit);
}

