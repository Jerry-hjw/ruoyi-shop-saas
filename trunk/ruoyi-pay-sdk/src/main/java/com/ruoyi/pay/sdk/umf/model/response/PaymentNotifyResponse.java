package com.ruoyi.pay.sdk.umf.model.response;

import com.ruoyi.pay.sdk.umf.model.MetaByArrayRetMsg;
import com.umf.api.payments.Payment;

/**
 * 联动支付结果通知传的参数
 *
 * @author yuelong.liang
 */
public class PaymentNotifyResponse extends BaseResponse {

    private MetaByArrayRetMsg meta;

    private Payment payment;

    public String getPaymentId() {
        return payment.getId();
    }

    public Payment getPayment() {
        return payment;
    }

    public void setPayment(Payment payment) {
        this.payment = payment;
    }

    @Override
    public MetaByArrayRetMsg getMeta() {
        return meta;
    }

    public void setMeta(MetaByArrayRetMsg meta) {
        this.meta = meta;
    }

}
