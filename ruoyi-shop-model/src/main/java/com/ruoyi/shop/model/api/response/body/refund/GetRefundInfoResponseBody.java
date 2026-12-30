package com.ruoyi.shop.model.api.response.body.refund;

import com.ruoyi.model.api.v1.response.body.ResponseBody;
import io.swagger.annotations.ApiModelProperty;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

public class GetRefundInfoResponseBody extends ResponseBody {

    @ApiModelProperty("退货id")
    private Long refundId;

    @ApiModelProperty("申请时间")
    private Date createTime;

    @ApiModelProperty("退货状态")
    private Integer status;

    @ApiModelProperty(value = "退货原因")
    private String reason;

    @ApiModelProperty(value = "退货金额")
    private BigDecimal refundAmount;

    @ApiModelProperty(value = "运费")
    private BigDecimal shippingAmount;

    @ApiModelProperty(value = "退货地址")
    private String refundArea;

    @ApiModelProperty(value = "退货收件人")
    private String name;

    @ApiModelProperty(value = "收件电话")
    private String phone;

    @ApiModelProperty(value = "物流公司")
    private String company;

    @ApiModelProperty(value = "物流单号")
    private String expressNumber;

    @ApiModelProperty(value = "退货商品")
    private List<ProductDetailModel> productDetailModels;

    public BigDecimal getShippingAmount() {
        return shippingAmount;
    }

    public void setShippingAmount(BigDecimal shippingAmount) {
        this.shippingAmount = shippingAmount;
    }

    public Long getRefundId() {
        return refundId;
    }

    public void setRefundId(Long refundId) {
        this.refundId = refundId;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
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

    public List<ProductDetailModel> getProductDetailModels() {
        return productDetailModels;
    }

    public void setProductDetailModels(List<ProductDetailModel> productDetailModels) {
        this.productDetailModels = productDetailModels;
    }

    public String getRefundArea() {
        return refundArea;
    }

    public void setRefundArea(String refundArea) {
        this.refundArea = refundArea;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getCompany() {
        return company;
    }

    public void setCompany(String company) {
        this.company = company;
    }

    public String getExpressNumber() {
        return expressNumber;
    }

    public void setExpressNumber(String expressNumber) {
        this.expressNumber = expressNumber;
    }
}
