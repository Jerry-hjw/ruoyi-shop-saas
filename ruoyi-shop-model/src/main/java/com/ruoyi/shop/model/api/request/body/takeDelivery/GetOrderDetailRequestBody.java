package com.ruoyi.shop.model.api.request.body.takeDelivery;

import com.ruoyi.model.api.v1.request.body.RequestBody;
import io.swagger.annotations.ApiModelProperty;

public class GetOrderDetailRequestBody extends RequestBody {
    @ApiModelProperty(value = "订单id", example = "120")
    private Long orderId;

    public Long getOrderId() {
        return orderId;
    }

    public void setOrderId(Long orderId) {
        this.orderId = orderId;
    }
}
