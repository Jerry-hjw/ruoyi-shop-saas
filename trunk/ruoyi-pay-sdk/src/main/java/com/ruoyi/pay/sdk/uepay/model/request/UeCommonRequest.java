package com.ruoyi.pay.sdk.uepay.model.request;

import com.ruoyi.pay.sdk.uepay.annotation.Signature;

import java.io.Serializable;

public class UeCommonRequest implements Serializable {
    /**
     * 交易代碼 UePayRequestTypeEnum
     */
    @Signature
    private String requestType;

    /**
     * 商戶號
     */
    @Signature
    private String merchantNo;

    /**
     * 參數 UePayRequestTypeEnum
     */
    private Object arguments;

    /**
     * 版本號 固定值“1.3”
     */
    @Signature
    private String appVersion;

    /**
     * 來源 1-pos 终端，2-server 服务器，3-web 网页， 4-其他
     */
    @Signature
    private String appSource;

    /**
     * 交易类型 固定值“JSAPI”
     */
    @Signature
    private String tradeType;

    /**
     * 簽名
     */
    private String clientSign;

    public String getRequestType() {
        return requestType;
    }

    public void setRequestType(String requestType) {
        this.requestType = requestType;
    }

    public String getMerchantNo() {
        return merchantNo;
    }

    public void setMerchantNo(String merchantNo) {
        this.merchantNo = merchantNo;
    }

    public Object getArguments() {
        return arguments;
    }

    public void setArguments(Object arguments) {
        this.arguments = arguments;
    }

    public String getAppVersion() {
        return appVersion;
    }

    public void setAppVersion(String appVersion) {
        this.appVersion = appVersion;
    }

    public String getAppSource() {
        return appSource;
    }

    public void setAppSource(String appSource) {
        this.appSource = appSource;
    }

    public String getTradeType() {
        return tradeType;
    }

    public void setTradeType(String tradeType) {
        this.tradeType = tradeType;
    }

    public String getClientSign() {
        return clientSign;
    }

    public void setClientSign(String clientSign) {
        this.clientSign = clientSign;
    }
}
