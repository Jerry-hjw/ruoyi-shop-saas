package com.ruoyi.pay.sdk.umf.model.meta;

import com.google.gson.annotations.SerializedName;

public abstract class BaseMeta {

    @SerializedName("ret_code")
    private String retCode;

    private String CONTENT;

    private String sign;

    @SerializedName("error_code")
    private String errorCode;

    public String getRetCode() {
        return retCode;
    }

    public void setRetCode(String retCode) {
        this.retCode = retCode;
    }

    public String getCONTENT() {
        return CONTENT;
    }

    public void setCONTENT(String CONTENT) {
        this.CONTENT = CONTENT;
    }

    public String getSign() {
        return sign;
    }

    public void setSign(String sign) {
        this.sign = sign;
    }

    public String getErrorCode() {
        return errorCode;
    }

    public void setErrorCode(String errorCode) {
        this.errorCode = errorCode;
    }
}
