package com.zoo.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.zoo.context.BaseContext;
import com.zoo.mapper.TicketOrderDetailMapper;
import com.zoo.mapper.TicketOrderMapper;
import com.zoo.model.dto.OrderDetailItemDTO;
import com.zoo.model.dto.OrderSubmitDTO;
import com.zoo.model.entity.TicketOrder;
import com.zoo.model.entity.TicketOrderDetail;
import com.zoo.model.enums.TicketTypeEnum;
import com.zoo.model.vo.OrderDetailItemVO;
import com.zoo.model.vo.OrderDetailVO;
import com.zoo.model.vo.OrderListItemVO;
import com.zoo.model.vo.OrderSubmitVO;
import com.zoo.result.PageResult;
import com.zoo.service.OrderService;
import jakarta.annotation.Resource;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class OrderServiceImpl implements OrderService {

    /** 待支付 */
    private static final int STATUS_UNPAID = 0;
    /** 已支付 */
    private static final int STATUS_PAID = 1;
    /** 已取消 */
    private static final int STATUS_CANCELLED = 5;

    @Resource
    private TicketOrderMapper ticketOrderMapper;
    @Resource
    private TicketOrderDetailMapper ticketOrderDetailMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public OrderSubmitVO submit(OrderSubmitDTO dto) {
        Long userId = BaseContext.getCurrentId();
        if (userId == null) {
            throw new RuntimeException("用户未登录");
        }
        if (dto.getDetails() == null || dto.getDetails().isEmpty()) {
            throw new RuntimeException("订单明细不能为空");
        }

        BigDecimal sum = BigDecimal.ZERO;
        List<TicketOrderDetail> details = new ArrayList<>();
        for (OrderDetailItemDTO item : dto.getDetails()) {
            if (item.getQuantity() == null || item.getQuantity() <= 0
                    || item.getUnitPrice() == null || item.getTicketType() == null) {
                throw new RuntimeException("票种类型、单价、数量不能为空且数量大于0");
            }
            if (!TicketTypeEnum.isValid(item.getTicketType())) {
                throw new RuntimeException("票种类型不合法，仅支持：1-成人票，2-儿童票，3-优待票");
            }
            BigDecimal subTotal = item.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity()));
            sum = sum.add(subTotal);
            TicketOrderDetail detail = new TicketOrderDetail();
            detail.setTicketType(item.getTicketType());
            detail.setUnitPrice(item.getUnitPrice());
            detail.setQuantity(item.getQuantity());
            detail.setSubTotal(subTotal);
            detail.setUsedQuantity(0);
            details.add(detail);
        }

        if (dto.getTotalAmount() == null || dto.getTotalAmount().compareTo(sum) != 0) {
            throw new RuntimeException("订单总金额与明细小计不一致");
        }
        if (dto.getVisitDate() == null) {
            throw new RuntimeException("预约入园日期不能为空");
        }

        String orderNo = String.valueOf(System.currentTimeMillis());
        TicketOrder order = new TicketOrder();
        order.setOrderNo(orderNo);
        order.setUserId(userId);
        order.setTotalAmount(dto.getTotalAmount());
        order.setVisitDate(dto.getVisitDate());
        order.setStatus(STATUS_UNPAID);
        ticketOrderMapper.insert(order);

        LocalDateTime now = LocalDateTime.now();
        for (TicketOrderDetail d : details) {
            d.setOrderNo(orderNo);
            d.setCreateTime(now);
            d.setUpdateTime(now);
        }
        ticketOrderDetailMapper.insertBatch(details);

        return OrderSubmitVO.builder().orderNo(orderNo).build();
    }

    @Override
    public void pay(String orderNo) {
        Long userId = BaseContext.getCurrentId();
        if (userId == null) {
            throw new RuntimeException("用户未登录");
        }
        TicketOrder order = ticketOrderMapper.selectByOrderNo(orderNo);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        if (!order.getUserId().equals(userId)) {
            throw new RuntimeException("无权操作该订单");
        }
        if (order.getStatus() != STATUS_UNPAID) {
            throw new RuntimeException("当前订单状态不允许支付");
        }
        order.setStatus(STATUS_PAID);
        ticketOrderMapper.update(order);
    }

    @Override
    public PageResult list(Integer page, Integer pageSize) {
        Long userId = BaseContext.getCurrentId();
        if (userId == null) {
            throw new RuntimeException("用户未登录");
        }
        if (page == null || page < 1) page = 1;
        if (pageSize == null || pageSize < 1) pageSize = 10;
        PageHelper.startPage(page, pageSize);
        List<OrderListItemVO> list = ticketOrderMapper.listByUserId(userId);
        PageInfo<OrderListItemVO> pageInfo = new PageInfo<>(list);
        return new PageResult(pageInfo.getTotal(), pageInfo.getList());
    }

    @Override
    public OrderDetailVO detail(String orderNo) {
        Long userId = BaseContext.getCurrentId();
        if (userId == null) {
            throw new RuntimeException("用户未登录");
        }
        TicketOrder order = ticketOrderMapper.selectByOrderNo(orderNo);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        if (!order.getUserId().equals(userId)) {
            throw new RuntimeException("无权查看该订单");
        }
        OrderDetailVO vo = new OrderDetailVO();
        BeanUtils.copyProperties(order, vo);
        List<OrderDetailItemVO> detailVOs = ticketOrderDetailMapper.listByOrderNo(orderNo);
        vo.setDetails(detailVOs);
        return vo;
    }

    @Override
    public void cancel(String orderNo) {
        Long userId = BaseContext.getCurrentId();
        if (userId == null) {
            throw new RuntimeException("用户未登录");
        }
        TicketOrder order = ticketOrderMapper.selectByOrderNo(orderNo);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        if (!order.getUserId().equals(userId)) {
            throw new RuntimeException("无权操作该订单");
        }
        if (order.getStatus() != STATUS_UNPAID) {
            throw new RuntimeException("仅待支付订单可取消");
        }
        order.setStatus(STATUS_CANCELLED);
        ticketOrderMapper.update(order);
    }
}
