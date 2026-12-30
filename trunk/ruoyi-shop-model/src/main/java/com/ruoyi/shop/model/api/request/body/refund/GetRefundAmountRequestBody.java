package com.ruoyi.shop.model.api.request.body.refund;

import com.ruoyi.model.api.v1.request.body.RequestBody;
import io.swagger.annotations.ApiModelProperty;

public class GetRefundAmountRequestBody extends RequestBody {

    private String[] returnItemArr;

    @ApiModelProperty(value = "订单ID")
    private Long orderId;

    public String[] getReturnItemArr() {
        return returnItemArr;
    }

    public void setReturnItemArr(String[] returnItemArr) {
        this.returnItemArr = returnItemArr;
    }

    public Long getOrderId() {
        return orderId;
    }

    public void setOrderId(Long orderId) {
        this.orderId = orderId;
    }
}
