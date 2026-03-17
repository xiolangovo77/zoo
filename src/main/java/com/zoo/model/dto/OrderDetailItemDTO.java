package com.zoo.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Schema(description = "下单时单条票种明细")
public class OrderDetailItemDTO {

    @Schema(description = "票种类型：1-成人票，2-儿童票，3-优待票", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer ticketType;

    @Schema(description = "单价", requiredMode = Schema.RequiredMode.REQUIRED)
    private BigDecimal unitPrice;

    @Schema(description = "数量", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer quantity;
}
