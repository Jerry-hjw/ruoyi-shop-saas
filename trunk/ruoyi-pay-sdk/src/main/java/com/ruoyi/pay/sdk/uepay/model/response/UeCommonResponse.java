package com.ruoyi.pay.sdk.uepay.model.response;

import java.io.Serializable;

public class UeCommonResponse implements Serializable {
    /**
     * 交易代碼 UePayRequestTypeEnum
     */
    private String requestType;

    /**
     * 提示資訊
     */
    private String message;

    /**
     * 提示編碼
     */
    private String retCode;

    /**
     * 結果 false : 失敗 true : 成功
     */
    private String result;

    /**
     * 返回參數 與具體交易相關的報文體，根據交易的不同，包含的元素內容有差別。
     */
    private String results;
    private Object resultObj;

    public String getRequestType() {
        return requestType;
    }

    public void setRequestType(String requestType) {
        this.requestType = requestType;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getRetCode() {
        return retCode;
    }

    public void setRetCode(String retCode) {
        this.retCode = retCode;
    }

    public String getResult() {
        return result;
    }

    public void setResult(String result) {
        this.result = result;
    }

    public String getResults() {
        return results;
    }

    public void setResults(String results) {
        this.results = results;
    }

    public Object getResultObj() {
        return resultObj;
    }

    public void setResultObj(Object resultObj) {
        this.resultObj = resultObj;
    }
}
