package com.ruoyi.shop.model.api.response.body;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.model.api.v1.response.body.ResponseBody;

import java.math.BigDecimal;
import java.util.Date;

public class GetCommissionDetailResponseBody extends ResponseBody {

    // 订单
    private Integer status;
    private String orderSn;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date orderTime;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date commissionTime;
    private BigDecimal payAmount;
    private BigDecimal refundAmount;
    private BigDecimal commissionAmount;
    private String receiverName;
    private String receiverPhone;
    private BigDecimal refundPercent;
    private BigDecimal totalAmount;
    private Integer warehouseType;

    // 提现单
    private Integer withdrawStatus;
    private BigDecimal withdrawAmount;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date withdrawTime;
    private BigDecimal withdrawCharge;
    private String bankCardNumber;
    private String withdrawSerialNumber;
    private BigDecimal arrivalAmount;

    // 加盟商结算单
    private String settleSn;
    private BigDecimal settleAmount;
    private BigDecimal settleAmountTotal;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date settleTime;
    private String baseProfitPercent;
    private BigDecimal baseAmount;
    private String superProfitPercent;
    private BigDecimal superAmount;

    public String getSettleSn() {
        return settleSn;
    }

    public void setSettleSn(String settleSn) {
        this.settleSn = settleSn;
    }

    public BigDecimal getSettleAmount() {
        return settleAmount;
    }

    public void setSettleAmount(BigDecimal settleAmount) {
        this.settleAmount = settleAmount;
    }

    public BigDecimal getSettleAmountTotal() {
        return settleAmountTotal;
    }

    public void setSettleAmountTotal(BigDecimal settleAmountTotal) {
        this.settleAmountTotal = settleAmountTotal;
    }

    public Date getSettleTime() {
        return settleTime;
    }

    public void setSettleTime(Date settleTime) {
        this.settleTime = settleTime;
    }

    public String getBaseProfitPercent() {
        return baseProfitPercent;
    }

    public void setBaseProfitPercent(String baseProfitPercent) {
        this.baseProfitPercent = baseProfitPercent;
    }

    public BigDecimal getBaseAmount() {
        return baseAmount;
    }

    public void setBaseAmount(BigDecimal baseAmount) {
        this.baseAmount = baseAmount;
    }

    public String getSuperProfitPercent() {
        return superProfitPercent;
    }

    public void setSuperProfitPercent(String superProfitPercent) {
        this.superProfitPercent = superProfitPercent;
    }

    public BigDecimal getSuperAmount() {
        return superAmount;
    }

    public void setSuperAmount(BigDecimal superAmount) {
        this.superAmount = superAmount;
    }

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

    public BigDecimal getRefundPercent() {
        return refundPercent;
    }

    public void setRefundPercent(BigDecimal refundPercent) {
        this.refundPercent = refundPercent;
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

    public BigDecimal getRefundAmount() {
        return refundAmount;
    }

    public void setRefundAmount(BigDecimal refundAmount) {
        this.refundAmount = refundAmount;
    }

    public BigDecimal getCommissionAmount() {
        return commissionAmount;
    }

    public void setCommissionAmount(BigDecimal commissionAmount) {
        this.commissionAmount = commissionAmount;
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
}
