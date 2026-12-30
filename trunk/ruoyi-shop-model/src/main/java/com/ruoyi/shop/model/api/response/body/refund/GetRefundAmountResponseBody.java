package com.ruoyi.shop.model.api.response.body.refund;

import com.ruoyi.model.api.v1.response.body.ResponseBody;
import io.swagger.annotations.ApiModelProperty;

import java.math.BigDecimal;

public class GetRefundAmountResponseBody extends ResponseBody {

    @ApiModelProperty("退货金额")
    private BigDecimal refundPriceSum;

    @ApiModelProperty("应退款金额")
    private BigDecimal refundAmount;

    @ApiModelProperty("优惠金额")
    private BigDecimal discountAmount;

    @ApiModelProperty("会员等级抵扣")
    private BigDecimal memberDiscountAmount;

    @ApiModelProperty(value = "积分")
    private BigDecimal integration;

    @ApiModelProperty(value = "积分抵扣金额")
    private BigDecimal integrationAmount;

    @ApiModelProperty(value = "退优惠金额")
    private BigDecimal refundDiscountAmount;

    @ApiModelProperty(value = "退款比例")
    private BigDecimal refundPercent;

    @ApiModelProperty(value = "退手续费")
    private BigDecimal refundChargeAmount;

    public BigDecimal getRefundPercent() {
        return refundPercent;
    }

    public void setRefundPercent(BigDecimal refundPercent) {
        this.refundPercent = refundPercent;
    }

    public BigDecimal getRefundAmount() {
        return refundAmount;
    }

    public void setRefundAmount(BigDecimal refundAmount) {
        this.refundAmount = refundAmount;
    }

    public BigDecimal getDiscountAmount() {
        return discountAmount;
    }

    public void setDiscountAmount(BigDecimal discountAmount) {
        this.discountAmount = discountAmount;
    }

    public BigDecimal getIntegration() {
        return integration;
    }

    public void setIntegration(BigDecimal integration) {
        this.integration = integration;
    }

    public BigDecimal getRefundDiscountAmount() {
        return refundDiscountAmount;
    }

    public void setRefundDiscountAmount(BigDecimal refundDiscountAmount) {
        this.refundDiscountAmount = refundDiscountAmount;
    }

    public BigDecimal getRefundPriceSum() {
        return refundPriceSum;
    }

    public void setRefundPriceSum(BigDecimal refundPriceSum) {
        this.refundPriceSum = refundPriceSum;
    }

    public BigDecimal getMemberDiscountAmount() {
        return memberDiscountAmount;
    }

    public void setMemberDiscountAmount(BigDecimal memberDiscountAmount) {
        this.memberDiscountAmount = memberDiscountAmount;
    }

    public BigDecimal getIntegrationAmount() {
        return integrationAmount;
    }

    public void setIntegrationAmount(BigDecimal integrationAmount) {
        this.integrationAmount = integrationAmount;
    }

    public BigDecimal getRefundChargeAmount() {
        return refundChargeAmount;
    }

    public void setRefundChargeAmount(BigDecimal refundChargeAmount) {
        this.refundChargeAmount = refundChargeAmount;
    }
}
