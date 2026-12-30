package com.ruoyi.pay.sdk.easylinkmall.core;

import com.ruoyi.pay.sdk.easylinkmall.model.callback.ElmallPayBackendRequest;
import com.ruoyi.pay.sdk.easylinkmall.model.frontend.ElmallPayFrontendRequest;
import org.apache.log4j.Logger;

/**
 * __REDACTED_BRAND__交易通知组件类
 *
 * @author Ben.
 */
public final class Nofities extends ElComponent {

    @SuppressWarnings("unused")
    private final Logger logger = Logger.getLogger(this.getClass());

    protected Nofities(ElmallPay elmallPay) {
        super(elmallPay);
    }

    public void backend(ElmallPayBackendRequest request) {
        // 1.验证签名信息是否正确
        this.validateSignature(request);
    }

    public void frontend(ElmallPayFrontendRequest request) {
        // 1.验证签名信息是否正确
        this.validateSignature(request);
    }

}
