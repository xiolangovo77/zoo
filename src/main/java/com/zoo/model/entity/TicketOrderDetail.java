package com.zoo.model.entity;

import io.swagger.v3.oas.annotations.Hidden;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Schema(description = "门票订单明细表")
public class TicketOrderDetail {

    @Schema(description = "明细 ID")
    private Long id;

    @Schema(description = "归属的订单号")
    private String orderNo;

    @Schema(description = "票种类型：1-成人票，2-儿童票，3-优待票")
    private Integer ticketType;

    @Schema(description = "购买时的单价")
    private BigDecimal unitPrice;

    @Schema(description = "购买数量")
    private Integer quantity;

    @Schema(description = "该票种小计金额")
    private BigDecimal subTotal;

    @Schema(description = "已核销/已入园的数量")
    private Integer usedQuantity;

    @Hidden
    @Schema(description = "逻辑删除：0-未删除，1-已删除")
    private Integer isDeleted;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;
}
