package com.ruoyi.pay.sdk.easylink.model.callback;


import com.ruoyi.pay.sdk.easylink.annotation.Signature;

@SuppressWarnings("serial")
public class ElRefundBackendRequest extends ElPayBackendRequest {
    /**
     * 退款时才有的账单状态域
     */
    @Signature
    protected String paymentStatus;
    /**
     * 退款时才有的交易编号
     */
    @Signature
    protected String paymentInfoId;

    public String getPaymentStatus() {
        return paymentStatus;
    }

    public void setPaymentStatus(String paymentStatus) {
        this.paymentStatus = paymentStatus;
    }

    public String getPaymentInfoId() {
        return paymentInfoId;
    }

    public void setPaymentInfoId(String paymentInfoId) {
        this.paymentInfoId = paymentInfoId;
    }

}
