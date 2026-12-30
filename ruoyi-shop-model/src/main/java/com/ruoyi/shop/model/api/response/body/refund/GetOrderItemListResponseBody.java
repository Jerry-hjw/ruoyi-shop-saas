package com.ruoyi.shop.model.api.response.body.refund;

import com.ruoyi.model.api.v1.response.body.ResponseBody;
import com.ruoyi.shop.domain.ShopOrderReturnReason;
import io.swagger.annotations.ApiModelProperty;

import java.math.BigDecimal;
import java.util.List;

public class GetOrderItemListResponseBody extends ResponseBody {

    @ApiModelProperty(value = "商品列表")
    private List<ProductDetailModel> productDetailModelList;
    @ApiModelProperty(value = "退货金额")
    private BigDecimal refundPriceSum;

    @ApiModelProperty(value = "退积分")
    private BigDecimal Integration;

    @ApiModelProperty(value = "退积分抵扣")
    private BigDecimal integrationAmount;

    @ApiModelProperty(value = "仓库类型")
    private Integer warehouseType;

    @ApiModelProperty(value = "退优惠券")
    private BigDecimal couponDiscountAmount;

    @ApiModelProperty(value = "退会员抵扣")
    private BigDecimal memberDiscountAmount;

    @ApiModelProperty(value = "退邮费")
    private BigDecimal shippingAmount;

    @ApiModelProperty(value = "退手续费")
    private BigDecimal chargeAmount;

    @ApiModelProperty(value = "应退款金额")
    private BigDecimal refundAmount;

    @ApiModelProperty(value = "支付类型")
    private Integer payType;

    @ApiModelProperty(value = "是否只支持全额退款（UPOP支付专用）,1为是")
    private Integer upopRefundType;


    @ApiModelProperty(value = "退货原因")
    private List<ShopOrderReturnReason> shopOrderReturnReasons;


    public BigDecimal getShippingAmount() {
        return shippingAmount;
    }

    public void setShippingAmount(BigDecimal shippingAmount) {
        this.shippingAmount = shippingAmount;
    }

    public List<ProductDetailModel> getProductDetailModelList() {
        return productDetailModelList;
    }

    public void setProductDetailModelList(List<ProductDetailModel> productDetailModelList) {
        this.productDetailModelList = productDetailModelList;
    }

    public BigDecimal getRefundAmount() {
        return refundAmount;
    }

    public void setRefundAmount(BigDecimal refundAmount) {
        this.refundAmount = refundAmount;
    }


    public BigDecimal getIntegration() {
        return Integration;
    }

    public void setIntegration(BigDecimal integration) {
        Integration = integration;
    }

    public List<ShopOrderReturnReason> getShopOrderReturnReasons() {
        return shopOrderReturnReasons;
    }

    public void setShopOrderReturnReasons(List<ShopOrderReturnReason> shopOrderReturnReasons) {
        this.shopOrderReturnReasons = shopOrderReturnReasons;
    }

    public Integer getWarehouseType() {
        return warehouseType;
    }

    public void setWarehouseType(Integer warehouseType) {
        this.warehouseType = warehouseType;
    }

    public Integer getPayType() {
        return payType;
    }

    public void setPayType(Integer payType) {
        this.payType = payType;
    }

    public Integer getUpopRefundType() {
        return upopRefundType;
    }

    public void setUpopRefundType(Integer upopRefundType) {
        this.upopRefundType = upopRefundType;
    }

    public BigDecimal getRefundPriceSum() {
        return refundPriceSum;
    }

    public void setRefundPriceSum(BigDecimal refundPriceSum) {
        this.refundPriceSum = refundPriceSum;
    }

    public BigDecimal getCouponDiscountAmount() {
        return couponDiscountAmount;
    }

    public void setCouponDiscountAmount(BigDecimal couponDiscountAmount) {
        this.couponDiscountAmount = couponDiscountAmount;
    }

    public BigDecimal getMemberDiscountAmount() {
        return memberDiscountAmount;
    }

    public void setMemberDiscountAmount(BigDecimal memberDiscountAmount) {
        this.memberDiscountAmount = memberDiscountAmount;
    }

    public BigDecimal getChargeAmount() {
        return chargeAmount;
    }

    public void setChargeAmount(BigDecimal chargeAmount) {
        this.chargeAmount = chargeAmount;
    }

    public BigDecimal getIntegrationAmount() {
        return integrationAmount;
    }

    public void setIntegrationAmount(BigDecimal integrationAmount) {
        this.integrationAmount = integrationAmount;
    }
}
