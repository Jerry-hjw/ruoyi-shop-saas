package com.ruoyi.pay.sdk.uepay.model.request;

import com.ruoyi.pay.sdk.uepay.annotation.Signature;

import java.io.Serializable;

public class UePayRequest implements Serializable {
    /**
     * 訂單號
     */
    @Signature
    private String orderNo;

    /**
     * 商品描述
     */
    @Signature
    private String body;

    /**
     * 商品详情
     */
    @Signature
    private String detail;

    /**
     * 訂單金額 以分為單位，幣種：MOP
     */
    @Signature
    private String amt;

    /**
     * 支付方式 固定值：wx
     */
    @Signature
    private String payMethod;

    /**
     * 微信用戶
     * openid
     */
    @Signature
    private String openid;

    /**
     * 回調地址
     */
    @Signature
    private String notifyUrl;

    /**
     * 终端 IP
     */
    @Signature
    private String spbillCreateIp;

    /**
     * 附加數據
     */
    @Signature
    private String attach;

    public String getOrderNo() {
        return orderNo;
    }

    public void setOrderNo(String orderNo) {
        this.orderNo = orderNo;
    }

    public String getBody() {
        return body;
    }

    public void setBody(String body) {
        this.body = body;
    }

    public String getDetail() {
        return detail;
    }

    public void setDetail(String detail) {
        this.detail = detail;
    }

    public String getAmt() {
        return amt;
    }

    public void setAmt(String amt) {
        this.amt = amt;
    }

    public String getPayMethod() {
        return payMethod;
    }

    public void setPayMethod(String payMethod) {
        this.payMethod = payMethod;
    }

    public String getOpenid() {
        return openid;
    }

    public void setOpenid(String openid) {
        this.openid = openid;
    }

    public String getNotifyUrl() {
        return notifyUrl;
    }

    public void setNotifyUrl(String notifyUrl) {
        this.notifyUrl = notifyUrl;
    }

    public String getSpbillCreateIp() {
        return spbillCreateIp;
    }

    public void setSpbillCreateIp(String spbillCreateIp) {
        this.spbillCreateIp = spbillCreateIp;
    }

    public String getAttach() {
        return attach;
    }

    public void setAttach(String attach) {
        this.attach = attach;
    }
}
