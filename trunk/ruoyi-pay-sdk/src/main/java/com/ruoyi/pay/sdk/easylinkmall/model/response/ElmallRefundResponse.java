package com.ruoyi.pay.sdk.easylinkmall.model.response;

import org.hibernate.validator.constraints.NotEmpty;

/**
 * __REDACTED_BRAND__网关前台 退款响应参数
 *
 * @author zhengyu
 */
@SuppressWarnings("serial")
public class ElmallRefundResponse extends ElmallBaseResponse {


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
     * 原商戶交易編號
     */
    private String originalOrderNumber;

    /**
     * 支付訂單號
     */
    private String paymentId;

    /**
     * 交易金額
     */
    private String transAmount;

    /**
     * 交易幣種
     */
    private String transCurrency;

    /**
     * 退款金額
     */
    private String refundAmount;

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

    public String getOriginalOrderNumber() {
        return originalOrderNumber;
    }

    public void setOriginalOrderNumber(String originalOrderNumber) {
        this.originalOrderNumber = originalOrderNumber;
    }

    public String getPaymentId() {
        return paymentId;
    }

    public void setPaymentId(String paymentId) {
        this.paymentId = paymentId;
    }

    public String getTransAmount() {
        return transAmount;
    }

    public void setTransAmount(String transAmount) {
        this.transAmount = transAmount;
    }

    public String getTransCurrency() {
        return transCurrency;
    }

    public void setTransCurrency(String transCurrency) {
        this.transCurrency = transCurrency;
    }

    public String getRefundAmount() {
        return refundAmount;
    }

    public void setRefundAmount(String refundAmount) {
        this.refundAmount = refundAmount;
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
        return "EmallRefundResponse [transType=" + transType + ", merId=" + merId + ", orderNumber=" + orderNumber
                + ", originalOrderNumber=" + originalOrderNumber + ", paymentId=" + paymentId + ", transAmount="
                + transAmount + ", transCurrency=" + transCurrency + ", refundAmount=" + refundAmount
                + ", paymentResult=" + paymentResult + ", respCode=" + respCode + ", respMsg=" + respMsg
                + ", merReserved=" + merReserved + "]";
    }


}
