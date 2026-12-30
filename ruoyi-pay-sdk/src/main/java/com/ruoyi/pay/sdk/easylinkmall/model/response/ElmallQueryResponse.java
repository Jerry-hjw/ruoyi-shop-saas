package com.ruoyi.pay.sdk.easylinkmall.model.response;

import org.hibernate.validator.constraints.NotEmpty;

/**
 * __REDACTED_BRAND__查询响应参数
 *
 * @author Ben.
 */
@SuppressWarnings("serial")
public class ElmallQueryResponse extends ElmallBaseResponse {


    /**
     * 交易類型
     */
    private String transType;

    /**
     * 商戶代碼
     */
    private String merId;

    /**
     * 商戶交易編號
     */
    private String orderNumber;

    /**
     * 支付訂單號
     */
    private String paymentId;

    /**
     * 訂單幣種
     */
    private String orderCurrency;

    /**
     * 訂單金額
     */
    private String orderAmount;

    /**
     * 支付結果
     */
    private String paymentResult;

    /**
     * 響應碼
     */
    private String respCode;

    /**
     * 響應碼描述
     */
    private String respMsg;

    /**
     * 商戶保留域
     */
    private String merReserved;

    public String getTransType() {
        return transType;
    }

    public void setTransType(String transType) {
        this.transType = transType;
    }

    public String getMerId() {
        return merId;
    }

    public void setMerId(String merId) {
        this.merId = merId;
    }

    public String getOrderNumber() {
        return orderNumber;
    }

    public void setOrderNumber(String orderNumber) {
        this.orderNumber = orderNumber;
    }

    public String getPaymentId() {
        return paymentId;
    }

    public void setPaymentId(String paymentId) {
        this.paymentId = paymentId;
    }

    public String getOrderCurrency() {
        return orderCurrency;
    }

    public void setOrderCurrency(String orderCurrency) {
        this.orderCurrency = orderCurrency;
    }

    public String getOrderAmount() {
        return orderAmount;
    }

    public void setOrderAmount(String orderAmount) {
        this.orderAmount = orderAmount;
    }

    public String getPaymentResult() {
        return paymentResult;
    }

    public void setPaymentResult(String paymentResult) {
        this.paymentResult = paymentResult;
    }

    public String getRespCode() {
        return respCode;
    }

    public void setRespCode(String respCode) {
        this.respCode = respCode;
    }

    public String getRespMsg() {
        return respMsg;
    }

    public void setRespMsg(String respMsg) {
        this.respMsg = respMsg;
    }

    public String getMerReserved() {
        return merReserved;
    }

    public void setMerReserved(String merReserved) {
        this.merReserved = merReserved;
    }

    @Override
    public String toString() {
        return "EmallQueryResponse [transType=" + transType + ", merId=" + merId + ", orderNumber=" + orderNumber
                + ", paymentId=" + paymentId + ", orderCurrency=" + orderCurrency + ", orderAmount=" + orderAmount
                + ", paymentResult=" + paymentResult + ", respCode=" + respCode + ", respMsg=" + respMsg
                + ", merReserved=" + merReserved + "]";
    }

}
