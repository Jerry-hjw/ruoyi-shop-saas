package com.ruoyi.pay.sdk.umfDomestic.core;


/**
 * umf 构造器
 *
 * @author yuelong.liang
 */
public class UmfDomesticBuilder {

    private UmfDomesticApi umfDomesticApi;

    private UmfDomesticBuilder() {

    }

    public static UmfDomesticBuilder newBuilder(PublicPayment publicPayment, PayQuery payQuery, GeneralRefund generalRefund, RefundQuery refundQuery, Cancel cancel) {
        UmfDomesticBuilder umfDomesticBuilder = new UmfDomesticBuilder();
        umfDomesticBuilder.umfDomesticApi = new UmfDomesticApi(publicPayment, payQuery, generalRefund, refundQuery,cancel);
        return umfDomesticBuilder;
    }

    public UmfDomesticApi build() {
        return umfDomesticApi;
    }

}
