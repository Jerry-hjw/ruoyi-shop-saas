package com.ruoyi.model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

public class DistributorProfitDetailModel implements Serializable {

    // 订单
    private Integer status;
    private String orderSn;
    private Date orderTime;
    private Date commissionTime;
    private BigDecimal payAmount;
    private Integer refundType;
    private BigDecimal refundSaleAmount;
    private String receiverName;
    private String receiverPhone;
    private BigDecimal commissionAmount;
    private BigDecimal integrationAmount;
    private BigDecimal refundPercent;
    private BigDecimal tax;
    private Integer isReturnFreight;
    private BigDecimal freightAmount;
    private BigDecimal totalAmount;
    private Integer warehouseType;

    // 提现单
    private Integer withdrawStatus;
    private BigDecimal withdrawAmount;
    private Date withdrawTime;
    private BigDecimal withdrawCharge;
    private String bankCardNumber;
    private String withdrawSerialNumber;
    private BigDecimal arrivalAmount;

    public Integer getWarehouseType() {
        return warehouseType;
    }

    public void setWarehouseType(Integer warehouseType) {
        this.warehouseType = warehouseType;
    }

    public Integer getWithdrawStatus() {
        return withdrawStatus;
    }

    public void setWithdrawStatus(Integer withdrawStatus) {
        this.withdrawStatus = withdrawStatus;
    }

    public BigDecimal getWithdrawAmount() {
        return withdrawAmount;
    }

    public void setWithdrawAmount(BigDecimal withdrawAmount) {
        this.withdrawAmount = withdrawAmount;
    }

    public Date getWithdrawTime() {
        return withdrawTime;
    }

    public void setWithdrawTime(Date withdrawTime) {
        this.withdrawTime = withdrawTime;
    }

    public BigDecimal getWithdrawCharge() {
        return withdrawCharge;
    }

    public void setWithdrawCharge(BigDecimal withdrawCharge) {
        this.withdrawCharge = withdrawCharge;
    }

    public String getBankCardNumber() {
        return bankCardNumber;
    }

    public void setBankCardNumber(String bankCardNumber) {
        this.bankCardNumber = bankCardNumber;
    }

    public String getWithdrawSerialNumber() {
        return withdrawSerialNumber;
    }

    public void setWithdrawSerialNumber(String withdrawSerialNumber) {
        this.withdrawSerialNumber = withdrawSerialNumber;
    }

    public BigDecimal getArrivalAmount() {
        return arrivalAmount;
    }

    public void setArrivalAmount(BigDecimal arrivalAmount) {
        this.arrivalAmount = arrivalAmount;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public String getOrderSn() {
        return orderSn;
    }

    public void setOrderSn(String orderSn) {
        this.orderSn = orderSn;
    }

    public Date getOrderTime() {
        return orderTime;
    }

    public void setOrderTime(Date orderTime) {
        this.orderTime = orderTime;
    }

    public Date getCommissionTime() {
        return commissionTime;
    }

    public void setCommissionTime(Date commissionTime) {
        this.commissionTime = commissionTime;
    }

    public BigDecimal getPayAmount() {
        return payAmount;
    }

    public void setPayAmount(BigDecimal payAmount) {
        this.payAmount = payAmount;
    }

    public Integer getRefundType() {
        return refundType;
    }

    public void setRefundType(Integer refundType) {
        this.refundType = refundType;
    }

    public BigDecimal getRefundSaleAmount() {
        return refundSaleAmount;
    }

    public void setRefundSaleAmount(BigDecimal refundSaleAmount) {
        this.refundSaleAmount = refundSaleAmount;
    }

    public String getReceiverName() {
        return receiverName;
    }

    public void setReceiverName(String receiverName) {
        this.receiverName = receiverName;
    }

    public String getReceiverPhone() {
        return receiverPhone;
    }

    public void setReceiverPhone(String receiverPhone) {
        this.receiverPhone = receiverPhone;
    }

    public BigDecimal getCommissionAmount() {
        return commissionAmount;
    }

    public void setCommissionAmount(BigDecimal commissionAmount) {
        this.commissionAmount = commissionAmount;
    }

    public BigDecimal getIntegrationAmount() {
        return integrationAmount;
    }

    public void setIntegrationAmount(BigDecimal integrationAmount) {
        this.integrationAmount = integrationAmount;
    }

    public BigDecimal getRefundPercent() {
        return refundPercent;
    }

    public void setRefundPercent(BigDecimal refundPercent) {
        this.refundPercent = refundPercent;
    }

    public BigDecimal getTax() {
        return tax;
    }

    public void setTax(BigDecimal tax) {
        this.tax = tax;
    }

    public Integer getIsReturnFreight() {
        return isReturnFreight;
    }

    public void setIsReturnFreight(Integer isReturnFreight) {
        this.isReturnFreight = isReturnFreight;
    }

    public BigDecimal getFreightAmount() {
        return freightAmount;
    }

    public void setFreightAmount(BigDecimal freightAmount) {
        this.freightAmount = freightAmount;
    }
}