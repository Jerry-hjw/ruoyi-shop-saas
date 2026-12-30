package com.ruoyi.pay.sdk.easylink.core;

import com.ruoyi.pay.sdk.easylink.model.callback.ElPayBackendRequest;
import com.ruoyi.pay.sdk.easylink.model.frontend.ElPayFrontendRequest;
import org.apache.log4j.Logger;

/**
 * __REDACTED_BRAND__交易通知组件类
 *
 * @author Ben.
 */
public final class Nofities extends ElComponent {

    @SuppressWarnings("unused")
    private final Logger logger = Logger.getLogger(this.getClass());

    protected Nofities(ElPay elPay) {
        super(elPay);
    }

    public void backend(ElPayBackendRequest request) {
        // 1.验证签名信息是否正确
        this.validateSignature(request);
    }

    public void frontend(ElPayFrontendRequest request) {
        // 1.验证签名信息是否正确
        this.validateSignature(request);
    }

}
