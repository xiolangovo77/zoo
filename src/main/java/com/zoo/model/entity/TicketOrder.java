package com.zoo.model.entity;

import io.swagger.v3.oas.annotations.Hidden;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Schema(description = "门票订单主表")
public class TicketOrder {

    @Schema(description = "订单 ID")
    private Long id;

    @Schema(description = "业务订单号")
    private String orderNo;

    @Schema(description = "购买人 user_id")
    private Long userId;

    @Schema(description = "订单总支付金额")
    private BigDecimal totalAmount;

    @Schema(description = "预约入园日期")
    private LocalDate visitDate;

    @Schema(description = "状态：0-待支付, 1-已支付, 2-已部分入园, 3-已全部入园, 4-已退款, 5-已取消")
    private Integer status;

    @Hidden
    @Schema(description = "逻辑删除：0-未删除，1-已删除")
    private Integer isDeleted;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;
}
