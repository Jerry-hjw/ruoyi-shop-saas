package com.ruoyi.pay.sdk.easylinkmall.model.request;

import com.ruoyi.pay.sdk.easylinkmall.annotation.Signature;
import org.hibernate.validator.constraints.NotEmpty;

/**
 * __REDACTED_BRAND__退款请求参数
 *
 * @author Ben.
 */
@SuppressWarnings("serial")
public class ElmallRefundRequest extends ElmallBaseRequest {
    /**
     * 商戶交易編號
     */
    @NotEmpty
    @Signature
    private String orderNumber;
    /**
     * 原商戶交易編號
     */
    @NotEmpty
    @Signature
    private String originalOrderNumber;
    /**
     * 交易金額
     */
    @NotEmpty
    @Signature
    private String transAmount;
    /**
     * 交易幣種
     */
    @NotEmpty
    @Signature
    private String transCurrency;

    /**
     * 通知地址
     */
    @Signature
    private String callbackUrl;
    /**
     * 商戶保留域
     */
    @Signature
    private String merReserved;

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

    public String getCallbackUrl() {
        return callbackUrl;
    }

    public void setCallbackUrl(String callbackUrl) {
        this.callbackUrl = callbackUrl;
    }

    public String getMerReserved() {
        return merReserved;
    }

    public void setMerReserved(String merReserved) {
        this.merReserved = merReserved;
    }

}
