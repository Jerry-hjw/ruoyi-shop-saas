package com.ruoyi.pay.sdk.easylinkmall.model.request;

import com.ruoyi.pay.sdk.easylinkmall.annotation.Signature;

import java.io.Serializable;

/**
 * __REDACTED_BRAND__支付基础请求对象
 *
 * @author Ben.
 */
@SuppressWarnings("serial")
public class ElmallBaseRequest implements Serializable {

    @Signature
    protected String version;
    @Signature
    protected String charset;
    @Signature
    protected String signMethod = "SHA256";

    protected String signature;
    @Signature
    protected String merId;


    public String getVersion() {
        return version;
    }

    public void setVersion(String version) {
        this.version = version;
    }

    public String getCharset() {
        return charset;
    }

    public void setCharset(String charset) {
        this.charset = charset;
    }

    public String getSignMethod() {
        return signMethod;
    }

    public void setSignMethod(String signMethod) {
        this.signMethod = signMethod;
    }

    public String getSignature() {
        return signature;
    }

    public void setSignature(String signature) {
        this.signature = signature;
    }

    public String getMerId() {
        return merId;
    }

    public void setMerId(String merId) {
        this.merId = merId;
    }



}
