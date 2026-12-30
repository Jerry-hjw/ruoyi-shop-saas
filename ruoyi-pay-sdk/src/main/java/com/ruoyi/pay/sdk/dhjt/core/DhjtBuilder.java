package com.ruoyi.pay.sdk.dhjt.core;

public class DhjtBuilder {

    private DhjtApi dhjtApi;

    private DhjtBuilder() {
    }

    public static DhjtBuilder newBuilder(String secretKey) {
        DhjtBuilder builder = new DhjtBuilder();
        builder.dhjtApi = new DhjtApi(secretKey);
        return builder;
    }

    public DhjtApi build() {
        return dhjtApi.init();
    }
}
