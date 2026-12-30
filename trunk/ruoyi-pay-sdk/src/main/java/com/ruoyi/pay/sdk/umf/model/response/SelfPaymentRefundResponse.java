package com.ruoyi.pay.sdk.umf.model.response;

import com.ruoyi.pay.sdk.umf.model.RefundModel;
import com.umf.api.payments.Payment;
import com.umf.api.payments.Refund;

/**
 * umf 订单及退费查询响应参数
 * @author yuelong.liang
 */
public class SelfPaymentRefundResponse extends Response {

    private Payment payment;

    private RefundModel refund;

    public Payment getPayment() {
        return payment;
    }

    public void setPayment(Payment payment) {
        this.payment = payment;
    }

    public RefundModel getRefund() {
        return refund;
    }

    public void setRefund(RefundModel refund) {
        this.refund = refund;
    }
}
