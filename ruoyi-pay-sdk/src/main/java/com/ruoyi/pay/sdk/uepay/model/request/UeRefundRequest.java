package com.ruoyi.pay.sdk.uepay.model.request;

import com.ruoyi.pay.sdk.uepay.annotation.Signature;

import java.io.Serializable;

public class UeRefundRequest implements Serializable {

    /**
     * 退款訂單號
     */
    @Signature
    private String refundOrderNo;

    /**
     * 商戶原支付訂單號（和 tranNo 二選一）
     */
    @Signature
    private String orderNo;

    /**
     *  極易付原流水號（和orderNo二選一）
     */
    @Signature
    private String tranNo;

    /**
     * 支付方式 固定值：wx
     */
    @Signature
    private String payMethod;

    /**
     * 回調地址
     */
    @Signature
    private String notifyUrl;

    /**
     * 退款金額單位：分
     */
    @Signature
    private String refundAmt;

    public String getRefundOrderNo() {
        return refundOrderNo;
    }

    public void setRefundOrderNo(String refundOrderNo) {
        this.refundOrderNo = refundOrderNo;
    }

    public String getOrderNo() {
        return orderNo;
    }

    public void setOrderNo(String orderNo) {
        this.orderNo = orderNo;
    }

    public String getTranNo() {
        return tranNo;
    }

    public void setTranNo(String tranNo) {
        this.tranNo = tranNo;
    }

    public String getPayMethod() {
        return payMethod;
    }

    public void setPayMethod(String payMethod) {
        this.payMethod = payMethod;
    }

    public String getRefundAmt() {
        return refundAmt;
    }

    public void setRefundAmt(String refundAmt) {
        this.refundAmt = refundAmt;
    }

    public String getNotifyUrl() {
        return notifyUrl;
    }

    public void setNotifyUrl(String notifyUrl) {
        this.notifyUrl = notifyUrl;
    }
}
