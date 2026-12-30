package com.ruoyi.pay.sdk.umf.model.response;

import com.ruoyi.pay.sdk.umf.enums.UmfRetCodeEnum;
import com.umf.api.payments.Refund;
import com.umf.api.payments.enums.RefundState;

public class RefundResponse extends Response {
    private Refund refund;

    public String getRefundId() {
        return this.refund.getId();
    }

    public RefundState getState() {
        if (refund != null) {
            return refund.getState();
        }
        if (this.getRetCode() == null) {
            return RefundState.REFUND_FAIL;
        }
        if (UmfRetCodeEnum.CODE_00200096.getCode().equals(this.getRetCode())) {
            return RefundState.REFUND_PROCESS;
        }
        return RefundState.REFUND_FAIL;
    }

    public Refund getRefund() {
        return refund;
    }

    public void setRefund(Refund refund) {
        this.refund = refund;
    }

}
