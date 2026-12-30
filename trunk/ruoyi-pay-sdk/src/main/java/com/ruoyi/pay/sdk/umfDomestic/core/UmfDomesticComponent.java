package com.ruoyi.pay.sdk.umfDomestic.core;


import com.ruoyi.pay.sdk.umf.model.UmfToken;
import com.ruoyi.pay.sdk.umf.model.response.Response;
import com.ruoyi.pay.sdk.umf.util.GsonUtils;
import com.ruoyi.pay.sdk.umf.util.HttpUtils;
import com.ruoyi.pay.sdk.umf.util.JsonUtils;
import com.ruoyi.pay.sdk.umf.util.SignUtils;
import com.ruoyi.pay.sdk.umfDomestic.model.UmfDomesticToken;
import com.umf.api.payments.Payment;
import com.umf.api.payments.enums.PaymentMethod;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.security.PrivateKey;
import java.security.cert.X509Certificate;

/**
 * umf 基础组件
 *
 * @author yuelong.liang
 */
public abstract class UmfDomesticComponent {

    private Logger logger = LoggerFactory.getLogger(this.getClass());

    protected UmfDomesticToken umfDomesticToken;

    public UmfDomesticComponent() {
    }

    public UmfDomesticComponent(UmfDomesticToken umfDomesticToken) {
        this.umfDomesticToken = umfDomesticToken;
    }

    public UmfDomesticToken getUmfDomesticToken() {
        return umfDomesticToken;
    }

    public void setUmfDomesticToken(UmfDomesticToken umfDomesticToken) {
        this.umfDomesticToken = umfDomesticToken;
    }
}
