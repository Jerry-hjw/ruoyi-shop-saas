package com.ruoyi.pay.sdk.dhjt.core;


/**
 * 文档:http://dhjt.chinaums.com/online-pay-doc/index.html
 */

public class DhjtApi {

    private final String secretKey;

    private DhjtPay pay;
    private DhjtRefund refund;
    private DhjtQuery query;

    public DhjtApi(String secretKey) {
        this.secretKey = secretKey;
    }

    public DhjtApi init(){
        this.pay = new DhjtPay(this.secretKey);
        this.refund = new DhjtRefund(this.secretKey);
        this.query = new DhjtQuery(this.secretKey);
        return this;
    }

    public DhjtPay pay(){
        return this.pay;
    }

    public DhjtRefund refund(){
        return this.refund;
    }

    public DhjtQuery query(){
        return this.query;
    }
}
