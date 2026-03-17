package com.zoo.mapper;

import com.zoo.annotation.AutoFill;
import com.zoo.model.entity.TicketOrderDetail;
import com.zoo.model.enums.OperationType;
import com.zoo.model.vo.OrderDetailItemVO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface TicketOrderDetailMapper {

    @AutoFill(OperationType.INSERT)
    void insert(TicketOrderDetail detail);

    void insertBatch(List<TicketOrderDetail> details);

    List<OrderDetailItemVO> listByOrderNo(String orderNo);
}
