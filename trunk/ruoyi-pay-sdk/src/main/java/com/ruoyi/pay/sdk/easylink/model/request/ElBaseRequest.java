package com.ruoyi.pay.sdk.easylink.model.request;

import java.io.Serializable;

/**
 * __REDACTED_BRAND__支付基础请求对象
 *
 * @author Ben.
 */
@SuppressWarnings("serial")
public class ElBaseRequest implements Serializable {

    /**
     * 签名信息
     */
    protected String accessKey;

    public String getAccessKey() {
        return accessKey;
    }

    public void setAccessKey(String accessKey) {
        this.accessKey = accessKey;
    }

    @Override
    public String toString() {
        return "ElBaseRequest [accessKey = "__REDACTED_KEY__"]";
    }

}
