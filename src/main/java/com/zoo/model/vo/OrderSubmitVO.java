package com.zoo.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "下单成功返回")
public class OrderSubmitVO {

    @Schema(description = "订单号")
    private String orderNo;
}
