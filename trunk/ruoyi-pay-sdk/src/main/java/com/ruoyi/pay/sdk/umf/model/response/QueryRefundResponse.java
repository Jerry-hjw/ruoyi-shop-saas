package com.ruoyi.pay.sdk.umf.model.response;

import com.umf.api.payments.Refund;
import com.umf.api.payments.enums.RefundState;

public class QueryRefundResponse extends Response {

    private Refund refund;

    public Refund getRefund() {
        return refund;
    }

    public void setRefund(Refund refund) {
        this.refund = refund;
    }

    public RefundState getRefundState() {
        return refund.getState();
    }

}
