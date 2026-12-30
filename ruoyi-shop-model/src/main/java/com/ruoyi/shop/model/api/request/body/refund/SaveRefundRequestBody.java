package com.ruoyi.shop.model.api.request.body.refund;

import com.ruoyi.model.api.v1.request.body.RequestBody;
import com.ruoyi.shop.model.api.response.body.refund.ProductDetailModel;
import io.swagger.annotations.ApiModelProperty;

import java.math.BigDecimal;
import java.util.List;

public class SaveRefundRequestBody extends RequestBody {

    @ApiModelProperty(value = "订单id")
    private Long orderId;

    @ApiModelProperty(value = "退货原因编号")
    private Integer type;

    @ApiModelProperty(value = "退货原因")
    private String reason;

    @ApiModelProperty(value = "退货金额")
    private BigDecimal refundAmount;

    @ApiModelProperty(value = "退货说明")
    private String remarks;

    @ApiModelProperty(value = "退货凭证")
    private String img;

    @ApiModelProperty(value = "退货商品")
    private List<ProductDetailModel> productList;

    @ApiModelProperty(value = "需退积分")
    private BigDecimal integration;

    @ApiModelProperty(value = "需退积分抵扣金额")
    private BigDecimal integrationAmount;

    @ApiModelProperty(value = "退款商品总销售价")
    private BigDecimal refundPriceSum;

    @ApiModelProperty(value = "需退优惠金额")
    private BigDecimal refundDiscountAmount;

    @ApiModelProperty(value = "退会员折扣")
    private BigDecimal refundMemberDiscountAmount;

    @ApiModelProperty(value = "需退优惠金额")
    private BigDecimal refundChargeAmount;

    @ApiModelProperty(value = "退款比例")
    private BigDecimal refundPercent;

    public BigDecimal getRefundPercent() {
        return refundPercent;
    }

    public void setRefundPercent(BigDecimal refundPercent) {
        this.refundPercent = refundPercent;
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

    public Long getOrderId() {
        return orderId;
    }

    public void setOrderId(Long orderId) {
        this.orderId = orderId;
    }

    public Integer getType() {
        return type;
    }

    public void setType(Integer type) {
        this.type = type;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public BigDecimal getRefundAmount() {
        return refundAmount;
    }

    public void setRefundAmount(BigDecimal refundAmount) {
        this.refundAmount = refundAmount;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }

    public List<ProductDetailModel> getProductList() {
        return productList;
    }

    public void setProductList(List<ProductDetailModel> productList) {
        this.productList = productList;
    }

    public String getImg() {
        return img;
    }

    public void setImg(String img) {
        this.img = img;
    }

    public BigDecimal getIntegration() {
        return integration;
    }

    public void setIntegration(BigDecimal integration) {
        this.integration = integration;
    }

    public BigDecimal getIntegrationAmount() {
        return integrationAmount;
    }

    public void setIntegrationAmount(BigDecimal integrationAmount) {
        this.integrationAmount = integrationAmount;
    }

    public BigDecimal getRefundMemberDiscountAmount() {
        return refundMemberDiscountAmount;
    }

    public void setRefundMemberDiscountAmount(BigDecimal refundMemberDiscountAmount) {
        this.refundMemberDiscountAmount = refundMemberDiscountAmount;
    }

    public BigDecimal getRefundChargeAmount() {
        return refundChargeAmount;
    }

    public void setRefundChargeAmount(BigDecimal refundChargeAmount) {
        this.refundChargeAmount = refundChargeAmount;
    }
}
