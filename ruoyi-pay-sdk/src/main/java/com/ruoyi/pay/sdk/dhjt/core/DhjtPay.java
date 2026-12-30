package com.ruoyi.pay.sdk.dhjt.core;

import com.ruoyi.pay.sdk.dhjt.model.request.DhjtPayRequest;

public class DhjtPay extends DhjtComponent{

    private final String secretKey;

    public DhjtPay(String secretKey) {
        this.secretKey = secretKey;
    }

    public String pay(DhjtPayRequest request, String url) {
        // 1.检查参数是否合法
        this.checkParams(request);
        // 2.生成验签信息
        request.setSign(this.generateSignature(request, this.secretKey));
        String param = this.generateParam(request);
        return url + "?" + param;
    }

}
