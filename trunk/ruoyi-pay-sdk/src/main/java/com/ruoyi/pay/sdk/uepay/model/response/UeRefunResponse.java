package com.ruoyi.pay.sdk.uepay.model.response;

import java.io.Serializable;

public class UeRefunResponse  implements Serializable {
    /**
     * 退款金額單位：分
     */
    private String refundAmt;

    /**
     * 交易狀態 UePayTradeStateEnum
     */
    private String tradeState;

    /**
     *  極易付原流水號
     */
    private String tranNo;

    /**
     * 商戶原支付訂單號
     */
    private String orderNo;

    /**
     *  極易付退款流水號
     */
    private String refundTranNo;

    /**
     * 商戶的退款訂單號
     */
    private String refundOrderNo;

    public String getRefundAmt() {
        return refundAmt;
    }

    public void setRefundAmt(String refundAmt) {
        this.refundAmt = refundAmt;
    }

    public String getTradeState() {
        return tradeState;
    }

    public void setTradeState(String tradeState) {
        this.tradeState = tradeState;
    }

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

    public String getRefundTranNo() {
        return refundTranNo;
    }

    public void setRefundTranNo(String refundTranNo) {
        this.refundTranNo = refundTranNo;
    }

    public String getRefundOrderNo() {
        return refundOrderNo;
    }

    public void setRefundOrderNo(String refundOrderNo) {
        this.refundOrderNo = refundOrderNo;
    }
}
