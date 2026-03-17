package com.zoo.mapper;

import com.zoo.annotation.AutoFill;
import com.zoo.model.entity.TicketOrder;
import com.zoo.model.enums.OperationType;
import com.zoo.model.vo.OrderListItemVO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface TicketOrderMapper {

    @AutoFill(OperationType.INSERT)
    void insert(TicketOrder order);

    TicketOrder selectByOrderNo(String orderNo);

    List<OrderListItemVO> listByUserId(Long userId);

    @AutoFill(OperationType.UPDATE)
    void update(TicketOrder order);
}
