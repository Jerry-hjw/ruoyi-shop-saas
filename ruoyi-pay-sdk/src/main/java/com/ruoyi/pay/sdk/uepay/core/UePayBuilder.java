package com.ruoyi.pay.sdk.uepay.core;


public final class UePayBuilder {
    private UePayApi uePayApi;

    private UePayBuilder() {
    }

    public static UePayBuilder newBuilder(String secretKey) {
        UePayBuilder builder = new UePayBuilder();
        builder.uePayApi = new UePayApi(secretKey);
        return builder;
    }

    public UePayApi build() {
        return uePayApi.init();
    }
}
