package com.ruoyi.pay.sdk.easylinkmall.model.callback;

import com.ruoyi.pay.sdk.easylinkmall.annotation.Signature;
import com.ruoyi.pay.sdk.easylinkmall.model.request.ElmallBaseRequest;
import org.hibernate.validator.constraints.NotEmpty;


/**
 * __REDACTED_BRAND__支付callback对象
 *
 * @author wenqiang.li
 */
@SuppressWarnings("serial")
public class ElmallPayBackendRequest extends ElmallBaseRequest {

    /**
     * 賬單編號
     */
    @NotEmpty
    @Signature
    protected String paymentId;

    /**
     * 交易狀態
     */
    @NotEmpty
    @Signature
    protected String status;

    /**
     * 響應碼
     */
    @NotEmpty
    @Signature
    protected String respCode;

    /**
     * 響應碼描述
     */
    @NotEmpty
    @Signature
    protected String respMsg;

    /**
     * 清算匯率
     */
    @Signature
    protected String exchangeRate;

    /**
     * 清算日期
     */
    @Signature
    protected String settleDate;

    /**
     * 清算幣種
     */
    @Signature
    protected String settleCurrency;

    /**
     * 清算金額
     */
    @Signature
    protected String settleAmount;

    /**
     * 訂單幣種
     */
    @NotEmpty
    @Signature
    protected String orderCurrency;

    /**
     * 訂單金額
     */
    @NotEmpty
    @Signature
    protected String orderAmount;

    /**
     * 保留域
     */
    @Signature
    protected String reserved;

    public String getPaymentId() {
        return paymentId;
    }

    public void setPaymentId(String paymentId) {
        this.paymentId = paymentId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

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
        return "ElPayBackendRequest [paymentId=" + paymentId + ", status=" + status + ", respCode=" + respCode
                + ", respMsg=" + respMsg + ", exchangeRate=" + exchangeRate + ", settleDate=" + settleDate
                + ", settleCurrency=" + settleCurrency + ", settleAmount=" + settleAmount + ", orderCurrency="
                + orderCurrency + ", orderAmount=" + orderAmount + ", reserved=" + reserved + "]";
    }

}
