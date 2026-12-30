package com.ruoyi.pay.sdk.easylink.core;

/**
 * __REDACTED_BRAND__支付平台构建器
 *
 * @author Ben.
 */
public final class ElPayBuilder {

    private ElPay elPay;

    private ElPayBuilder() {
    }

    public static ElPayBuilder newBuilder(String secretKey) {
        ElPayBuilder builder = new ElPayBuilder();
        builder.elPay = new ElPay(secretKey);
        return builder;
    }

    public ElPay build() {
        return elPay.init();
    }
}
