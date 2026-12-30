package com.ruoyi.shop.model.api.request.body.refund;

import com.ruoyi.model.api.v1.request.body.RequestBody;
import io.swagger.annotations.ApiModelProperty;

public class SaveExpressInfoRequestBody extends RequestBody {

    @ApiModelProperty(value = "退货id")
    private Long refundId;

    @ApiModelProperty(value = "快递公司")
    private String company;

    @ApiModelProperty(value = "快递单号")
    private String number;

    public Long getRefundId() {
        return refundId;
    }

    public void setRefundId(Long refundId) {
        this.refundId = refundId;
    }

    public String getCompany() {
        return company;
    }

    public void setCompany(String company) {
        this.company = company;
    }

    public String getNumber() {
        return number;
    }

    public void setNumber(String number) {
        this.number = number;
    }
}
