package com.zoo.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Schema(description = "历史订单列表项")
public class OrderListItemVO {

    @Schema(description = "订单 ID")
    private Long id;

    @Schema(description = "订单号")
    private String orderNo;

    @Schema(description = "订单总金额")
    private BigDecimal totalAmount;

    @Schema(description = "预约入园日期")
    private LocalDate visitDate;

    @Schema(description = "状态：0-待支付, 1-已支付, 2-已部分入园, 3-已全部入园, 4-已退款, 5-已取消")
    private Integer status;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;
}
