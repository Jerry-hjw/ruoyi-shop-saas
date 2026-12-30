package com.ruoyi.shop.model.api.request.body.takeDelivery;

import com.ruoyi.model.api.v1.request.body.RequestBody;
import io.swagger.annotations.ApiModelProperty;

public class UpdateDeliveryApplyRequestBody extends RequestBody {
    @ApiModelProperty(value = "提货单id")
    private Long pickUpId;

    @ApiModelProperty(value = "订单id")
    private Long orderId;

    public Long getPickUpId() {
        return pickUpId;
    }

    public void setPickUpId(Long pickUpId) {
        this.pickUpId = pickUpId;
    }

    public Long getOrderId() {
        return orderId;
    }

    public void setOrderId(Long orderId) {
        this.orderId = orderId;
    }
}
