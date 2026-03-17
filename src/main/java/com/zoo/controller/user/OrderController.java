package com.zoo.controller.user;

import com.zoo.model.dto.OrderSubmitDTO;
import com.zoo.model.vo.OrderDetailVO;
import com.zoo.model.vo.OrderSubmitVO;
import com.zoo.result.PageResult;
import com.zoo.result.Result;
import com.zoo.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Tag(name = "C端订单相关接口")
@RestController
@RequestMapping("/user/order")
@Slf4j
public class OrderController {

    @Autowired
    private OrderService orderService;

    @Operation(summary = "用户下单")
    @PostMapping("/submit")
    public Result<OrderSubmitVO> submit(@RequestBody OrderSubmitDTO dto) {
        log.info("用户下单：{}", dto);
        OrderSubmitVO vo = orderService.submit(dto);
        return Result.success(vo);
    }

    @Operation(summary = "订单支付（点击即支付）")
    @PostMapping("/pay")
    public Result<Void> pay(@RequestParam String orderNo) {
        log.info("订单支付：orderNo={}", orderNo);
        orderService.pay(orderNo);
        return Result.success();
    }

    @Operation(summary = "历史订单分页查询")
    @GetMapping("/list")
    public Result<PageResult> list(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        log.info("历史订单分页：page={}, pageSize={}", page, pageSize);
        PageResult pageResult = orderService.list(page, pageSize);
        return Result.success(pageResult);
    }

    @Operation(summary = "订单详情")
    @GetMapping("/detail")
    public Result<OrderDetailVO> detail(@RequestParam String orderNo) {
        log.info("查询订单详情：orderNo={}", orderNo);
        OrderDetailVO vo = orderService.detail(orderNo);
        return Result.success(vo);
    }

    @Operation(summary = "取消订单")
    @PostMapping("/cancel")
    public Result<Void> cancel(@RequestParam String orderNo) {
        log.info("取消订单：orderNo={}", orderNo);
        orderService.cancel(orderNo);
        return Result.success();
    }
}
