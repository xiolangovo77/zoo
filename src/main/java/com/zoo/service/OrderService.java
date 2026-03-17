package com.zoo.service;

import com.zoo.model.dto.OrderSubmitDTO;
import com.zoo.model.vo.OrderDetailVO;
import com.zoo.model.vo.OrderListItemVO;
import com.zoo.model.vo.OrderSubmitVO;
import com.zoo.result.PageResult;

public interface OrderService {

    /**
     * 用户下单
     */
    OrderSubmitVO submit(OrderSubmitDTO dto);

    /**
     * 订单支付（简单实现：点击即支付）
     */
    void pay(String orderNo);

    /**
     * 历史订单分页查询
     */
    PageResult list(Integer page, Integer pageSize);

    /**
     * 订单详情
     */
    OrderDetailVO detail(String orderNo);

    /**
     * 取消订单（仅待支付可取消，状态改为 5-已取消）
     */
    void cancel(String orderNo);
}
