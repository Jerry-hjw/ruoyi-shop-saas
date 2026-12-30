package com.ruoyi.pay.sdk.uepay.model.request;

import com.ruoyi.pay.sdk.uepay.annotation.Signature;

import java.io.Serializable;

public class UeQueryRequest implements Serializable {
    /**
     * 商戶原支付訂單號（和 tranNo 二選一）
     */
    private String orderNo;

    /**
     *  極易付原流水號（和orderNo二選一）
     */
    @Signature
    private String tranNo;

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
}
