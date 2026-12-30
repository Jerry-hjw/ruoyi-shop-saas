package com.ruoyi.pay.sdk.umf.model.response;


import com.umf.api.payments.Payment;

/**
 * 下单 Response
 *
 * @author yuelong.liang
 */
public class PlaceOrderResponse extends Response {

    private Payment payment;

    public Payment getPayment() {
        return payment;
    }

    public void setPayment(Payment payment) {
        this.payment = payment;
    }

    public String getQrCodeUrl() {

        try {
            return this.getPayment().getPayer().getPayerInfo().getQrCodeScan().getQrCodeUrl();
        } catch (NullPointerException e) {
            throw new RuntimeException("Illegal invoke", e);
        }
    }

    public String getPaymentId() {
        try {
            return this.getPayment().getId();
        } catch (NullPointerException e) {
            throw new RuntimeException("PlaceOrder failed", e);
        }
    }

    public String getState() {

        try {
            return this.getPayment().getState().toString();
        } catch (NullPointerException e) {
            throw new RuntimeException("PlaceOrder failed", e);
        }
    }

    public String getExecuteSuccessTime() {
        try {
            return this.getPayment().getExecuteSuccessTime();
        } catch (NullPointerException e) {
            throw new RuntimeException("PlaceOrder failed", e);
        }
    }
}
