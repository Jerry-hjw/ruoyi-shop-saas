package com.ruoyi.pay.sdk.easylinkmall.model.frontend;

import com.ruoyi.pay.sdk.easylinkmall.annotation.Signature;
import com.ruoyi.pay.sdk.easylinkmall.model.request.ElmallBaseRequest;
import org.hibernate.validator.constraints.NotEmpty;


/**
 * __REDACTED_BRAND__ mall支付frontEnd对象
 *
 * @author zhengyu
 */
@SuppressWarnings("serial")
public class ElmallPayFrontendRequest extends ElmallBaseRequest {

    /**
     * 交易類型
     */
    @Signature
    private String transType;

    /**
     * 商戶代碼
     */
    @NotEmpty
    @Signature
    private String merId;

    /**
     * 商戶交易編號
     */
    @NotEmpty
    @Signature
    private String orderNumber;

    /**
     * 支付訂單號
     */
    @NotEmpty
    @Signature
    private String paymentId;

    /**
     * 訂單幣種
     */
    @NotEmpty
    @Signature
    private String orderCurrency;

    /**
     * 訂單金額
     */
    @NotEmpty
    @Signature
    private String orderAmount;

    /**
     * 支付結果
     */
    @NotEmpty
    @Signature
    private String paymentResult;

    /**
     * 響應碼
     */
    @NotEmpty
    @Signature
    private String respCode;

    /**
     * 響應碼描述
     */
    @NotEmpty
    @Signature
    private String respMsg;

    /**
     * 商戶保留域
     */
    @NotEmpty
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
        return "EmallNotifyResponse [transType=" + transType + ", merId=" + merId + ", orderNumber=" + orderNumber
                + ", paymentId=" + paymentId + ", orderCurrency=" + orderCurrency + ", orderAmount=" + orderAmount
                + ", paymentResult=" + paymentResult + ", respCode=" + respCode + ", respMsg=" + respMsg
                + ", merReserved=" + merReserved + "]";
    }

}
