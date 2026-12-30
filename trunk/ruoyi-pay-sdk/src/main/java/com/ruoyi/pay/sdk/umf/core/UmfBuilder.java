package com.ruoyi.pay.sdk.umf.core;


import java.security.PrivateKey;
import java.security.cert.X509Certificate;

/**
 * umf 构造器
 *
 * @author yuelong.liang
 */
public class UmfBuilder {

    private UmfApi umfApi;

    private UmfBuilder() {

    }

    public static UmfBuilder newBuilder(PlaceOrder placeOrder, Queries queries, RefundApi refundApi, ApplyToCustoms applyToCustoms) {
        UmfBuilder umfBuilder = new UmfBuilder();
        umfBuilder.umfApi = new UmfApi(placeOrder, queries, refundApi, applyToCustoms);
        return umfBuilder;
    }

    public UmfApi build() {
        return umfApi;
    }

}
