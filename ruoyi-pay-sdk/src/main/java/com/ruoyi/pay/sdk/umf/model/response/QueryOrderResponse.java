package com.ruoyi.pay.sdk.umf.model.response;

import com.umf.api.payments.Payment;
import com.umf.api.payments.enums.PaymentState;

public class QueryOrderResponse extends Response {

    private Payment payment;

    public Payment getPayment() {
        return payment;
    }

    public void setPayment(Payment payment) {
        this.payment = payment;
    }

    public PaymentState getPaymentState() {
        return this.payment.getState();
    }

    public String getSettleDate() {
        return this.payment.getSettleDate();
    }

    public String getExecuteSuccessTime() {
        return this.payment.getExecuteSuccessTime();
    }
}
