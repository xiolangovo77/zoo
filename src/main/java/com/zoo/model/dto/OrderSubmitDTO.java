package com.zoo.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
@Schema(description = "用户下单请求")
public class OrderSubmitDTO {

    @Schema(description = "预约入园日期", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDate visitDate;

    @Schema(description = "订单总金额", requiredMode = Schema.RequiredMode.REQUIRED)
    private BigDecimal totalAmount;

    @Schema(description = "票种明细列表", requiredMode = Schema.RequiredMode.REQUIRED)
    private List<OrderDetailItemDTO> details;
}
