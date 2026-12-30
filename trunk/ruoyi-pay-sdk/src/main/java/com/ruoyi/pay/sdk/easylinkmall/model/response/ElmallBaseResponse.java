package com.ruoyi.pay.sdk.easylinkmall.model.response;

import org.hibernate.validator.constraints.NotEmpty;

import java.io.Serializable;

/**
 * __REDACTED_BRAND__基础响应参数
 *
 * @author Ben.
 */
@SuppressWarnings("serial")
public class ElmallBaseResponse implements Serializable {

    /**
     * 響應碼
     */
    @NotEmpty
    private String respCode;

    /**
     * 響應碼描述
     */
    @NotEmpty
    private String respMsg;

    /**
     * 清算匯率
     */
    private String exchangeRate;

    /**
     * 清算日期
     */
    private String settleDate;

    /**
     * 清算幣種
     */
    private String settleCurrency;

    /**
     * 清算金額
     */
    private String settleAmount;

    /**
     * 定單幣種
     */
    @NotEmpty
    private String orderCurrency;

    /**
     * 定單金額
     */
    @NotEmpty
    private String orderAmount;

    /**
     * 商戶保留域
     */
    private String reserved;

    public String getRespCode() {
        return respCode;
    }

    public void setRespCode(String respCode) {
        this.respCode = respCode;
    }

    public String getRespMsg() {
        return respMsg;
    }

    public void setRespMsg(String respMsg) {
        this.respMsg = respMsg;
    }

    public String getExchangeRate() {
        return exchangeRate;
    }

    public void setExchangeRate(String exchangeRate) {
        this.exchangeRate = exchangeRate;
    }

    public String getSettleDate() {
        return settleDate;
    }

    public void setSettleDate(String settleDate) {
        this.settleDate = settleDate;
    }

    public String getSettleCurrency() {
        return settleCurrency;
    }

    public void setSettleCurrency(String settleCurrency) {
        this.settleCurrency = settleCurrency;
    }

    public String getSettleAmount() {
        return settleAmount;
    }

    public void setSettleAmount(String settleAmount) {
        this.settleAmount = settleAmount;
    }

    public String getOrderCurrency() {
        return orderCurrency;
    }

    public void setOrderCurrency(String orderCurrency) {
        this.orderCurrency = orderCurrency;
    }

    public String getOrderAmount() {
        return orderAmount;
    }

    public void setOrderAmount(String orderAmount) {
        this.orderAmount = orderAmount;
    }

    public String getReserved() {
        return reserved;
    }

    public void setReserved(String reserved) {
        this.reserved = reserved;
    }

    @Override
    public String toString() {
        return "ElBaseResponse [respCode=" + respCode + ", respMsg=" + respMsg + ", exchangeRate=" + exchangeRate
                + ", settleDate=" + settleDate + ", settleCurrency=" + settleCurrency + ", settleAmount=" + settleAmount
                + ", orderCurrency=" + orderCurrency + ", orderAmount=" + orderAmount + ", reserved=" + reserved + "]";
    }

}
