package com.ruoyi.pay.sdk.uepay.core;

public final class UePayApi {

    private final String secretKey;

    private UePay pay;
    private UeRefund refund;
    private UeQuery query;

    public UePayApi(String secretKey) {
        this.secretKey = secretKey;
    }

    public UePayApi init(){
        this.pay = new UePay(this.secretKey);
        this.refund = new UeRefund(this.secretKey);
        this.query = new UeQuery(this.secretKey);
        return this;
    }

    public UePay pay(){
        return this.pay;
    }

    public UeRefund refund(){
        return this.refund;
    }

    public UeQuery query(){
        return this.query;
    }

}
