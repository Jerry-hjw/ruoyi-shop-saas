package com.ruoyi.pay.sdk.uepay.model.response;

import java.io.Serializable;

public class UeQueryResponse implements Serializable {
    /**
     * 交易狀態 UePayTradeStateEnum
     */
    private String tradeState;

    /**
     * 訂單类型："1":消費單 "5":退款單
     */
    private String tranType;

    /**
     *  極易付原流水號
     */
    private String tranNo;

    /**
     *  微信流水號
     */
    private String wxNo;

    /**
    *  商戶上送訂單號(如果交易时上送则有，否则无)
     */
    private String orderNo;

    /**
     * 客戶實際扣款金額(澳門元)單位：分。
     */
    private String mopAmt;

    /**
     * 客戶實際扣款金額(港幣)單位：分。
     */
    private String hkdAmt;

    /**
     * 客戶實際扣款金額(人民幣)單位：分。
     * （仅支付订单有）
     */
    private String rmbAmt;

    /**
     * 訂單剩餘可退款金額(澳門元)單位：分
     */
    private String refundableAmt;

    /**
     * 支付時間
     */
    private String tradeTime;

    /**
     * 1. 支付成功
     * 2. 支付失敗
     * 3. 訂單發生過退款，退款詳情請查詢退款單
     * 訂單已全額退款
     */
    private String payLog;

    /**
     * 終端號
     */
    private String termianl;

    /**
     * 微信用戶付款記錄條形碼
     */
    private String wxBarcodeNo;

    public String getTradeState() {
        return tradeState;
    }

    public void setTradeState(String tradeState) {
        this.tradeState = tradeState;
    }

    public String getTranType() {
        return tranType;
    }

    public void setTranType(String tranType) {
        this.tranType = tranType;
    }

    public String getTranNo() {
        return tranNo;
    }

    public void setTranNo(String tranNo) {
        this.tranNo = tranNo;
    }

    public String getWxNo() {
        return wxNo;
    }

    public void setWxNo(String wxNo) {
        this.wxNo = wxNo;
    }

    public String getOrderNo() {
        return orderNo;
    }

    public void setOrderNo(String orderNo) {
        this.orderNo = orderNo;
    }

    public String getMopAmt() {
        return mopAmt;
    }

    public void setMopAmt(String mopAmt) {
        this.mopAmt = mopAmt;
    }

    public String getHkdAmt() {
        return hkdAmt;
    }

    public void setHkdAmt(String hkdAmt) {
        this.hkdAmt = hkdAmt;
    }

    public String getRmbAmt() {
        return rmbAmt;
    }

    public void setRmbAmt(String rmbAmt) {
        this.rmbAmt = rmbAmt;
    }

    public String getRefundableAmt() {
        return refundableAmt;
    }

    public void setRefundableAmt(String refundableAmt) {
        this.refundableAmt = refundableAmt;
    }

    public String getTradeTime() {
        return tradeTime;
    }

    public void setTradeTime(String tradeTime) {
        this.tradeTime = tradeTime;
    }

    public String getPayLog() {
        return payLog;
    }

    public void setPayLog(String payLog) {
        this.payLog = payLog;
    }

    public String getTermianl() {
        return termianl;
    }

    public void setTermianl(String termianl) {
        this.termianl = termianl;
    }

    public String getWxBarcodeNo() {
        return wxBarcodeNo;
    }

    public void setWxBarcodeNo(String wxBarcodeNo) {
        this.wxBarcodeNo = wxBarcodeNo;
    }
}
