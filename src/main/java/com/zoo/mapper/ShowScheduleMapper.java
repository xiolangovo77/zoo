package com.zoo.mapper;

import com.zoo.annotation.AutoFill;
import com.zoo.model.entity.ShowSchedule;
import com.zoo.model.enums.OperationType;
import org.apache.ibatis.annotations.Mapper;

import java.time.LocalDate;
import java.util.List;

@Mapper
public interface ShowScheduleMapper {

    @AutoFill(OperationType.INSERT)
    void insert(ShowSchedule schedule);

    void deleteById(Long id);

    ShowSchedule selectById(Long id);

    @AutoFill(OperationType.UPDATE)
    void update(ShowSchedule schedule);

    List<ShowSchedule> list(ShowSchedule condition);

    List<ShowSchedule> listByDate(LocalDate showDate);
}

