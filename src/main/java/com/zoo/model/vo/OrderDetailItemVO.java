package com.zoo.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Schema(description = "订单明细项")
public class OrderDetailItemVO {

    @Schema(description = "票种类型：1-成人票，2-儿童票，3-优待票")
    private Integer ticketType;

    @Schema(description = "单价")
    private BigDecimal unitPrice;

    @Schema(description = "数量")
    private Integer quantity;

    @Schema(description = "小计")
    private BigDecimal subTotal;

    @Schema(description = "已核销数量")
    private Integer usedQuantity;

}
