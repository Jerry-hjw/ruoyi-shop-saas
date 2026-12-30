package com.ruoyi.pay.sdk.uepay.model.response;

import org.codehaus.jackson.annotate.JsonProperty;

import java.io.Serializable;

public class UePayResponse implements Serializable {
    /**
     * 訂單號
     */
    private String tranNo;

    /**
     * 商品描述
     */
    private String orderNo;

    /**
     * 預下單 ID
     */
    private String prepayid;

    /**
     * 結果 false : 失敗 true : 成功
     */
    private String appid;

    /**
     * 時間戳
     */
    private String timestamp;

    /**
     * 隨機字串
     */
    private String noncestr;

    /**
     * 簽名方式
     */
    private String signtype;


    @JsonProperty(value = "package")
    private String upackage;

    /**
     * 支付簽名
     */
    private String paySign;

    public String getTranNo() {
        return tranNo;
    }

    public void setTranNo(String tranNo) {
        this.tranNo = tranNo;
    }

    public String getOrderNo() {
        return orderNo;
    }

    public void setOrderNo(String orderNo) {
        this.orderNo = orderNo;
    }

    public String getPrepayid() {
        return prepayid;
    }

    public void setPrepayid(String prepayid) {
        this.prepayid = prepayid;
    }

    public String getAppid() {
        return appid;
    }

    public void setAppid(String appid) {
        this.appid = appid;
    }

    public String getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(String timestamp) {
        this.timestamp = timestamp;
    }

    public String getNoncestr() {
        return noncestr;
    }

    public void setNoncestr(String noncestr) {
        this.noncestr = noncestr;
    }

    public String getSigntype() {
        return signtype;
    }

    public void setSigntype(String signtype) {
        this.signtype = signtype;
    }

    public String getUpackage() {
        return upackage;
    }

    public void setUpackage(String upackage) {
        this.upackage = upackage;
    }

    public String getPaySign() {
        return paySign;
    }

    public void setPaySign(String paySign) {
        this.paySign = paySign;
    }
}
