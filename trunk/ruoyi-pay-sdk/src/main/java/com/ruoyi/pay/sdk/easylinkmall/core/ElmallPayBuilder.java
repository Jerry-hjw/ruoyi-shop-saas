package com.ruoyi.pay.sdk.easylinkmall.core;

/**
 * __REDACTED_BRAND__网关前台 支付平台构建器
 *
 * @author zhengyu
 */
public final class ElmallPayBuilder {

    private ElmallPay elmallPay;

    private ElmallPayBuilder() {
    }

    public static ElmallPayBuilder newBuilder(String secretKey) {
        ElmallPayBuilder builder = new ElmallPayBuilder();
        builder.elmallPay = new ElmallPay(secretKey);
        return builder;
    }

    public ElmallPay build() {
        return elmallPay.init();
    }
}
