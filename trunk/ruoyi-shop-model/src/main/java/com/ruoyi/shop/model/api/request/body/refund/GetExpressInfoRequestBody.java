package com.ruoyi.shop.model.api.request.body.refund;

import com.ruoyi.model.api.v1.request.body.RequestBody;
import io.swagger.annotations.ApiModelProperty;

public class GetExpressInfoRequestBody extends RequestBody {
    @ApiModelProperty(value = "退款id")
    private Long refundId;

    public Long getRefundId() {
        return refundId;
    }

    public void setRefundId(Long refundId) {
        this.refundId = refundId;
    }
}
