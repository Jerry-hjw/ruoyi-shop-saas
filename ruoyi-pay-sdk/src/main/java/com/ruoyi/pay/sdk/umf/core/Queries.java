package com.ruoyi.pay.sdk.umf.core;


import com.ruoyi.pay.sdk.umf.model.UmfToken;
import com.ruoyi.pay.sdk.umf.model.response.QueryOrderResponse;
import com.ruoyi.pay.sdk.umf.model.response.SelfPaymentRefundResponse;
import com.ruoyi.pay.sdk.umf.util.UmfUrlUtils;
import com.umf.api.payments.Payment;
import com.umf.api.payments.Refund;

import java.security.PrivateKey;
import java.security.cert.X509Certificate;

/**
 * umf 查询组件
 *
 * @author yuelong.liang
 */
public class Queries extends UmfComponent {

    public Queries() {
    }

    public Queries(PrivateKey privateKey, X509Certificate x509Certificate, UmfToken umfToken) {
        super(privateKey, x509Certificate, umfToken);
    }

    /**
     * 订单查询
     *
     * @param payment payment
     * @return QueryOrderResponse
     */
    public QueryOrderResponse queryOrder(Payment payment) {
        return get(UmfUrlUtils.getPaymentSearch(payment.getId().toString()), QueryOrderResponse.class);
    }

    /**
     * 订单查询
     *
     * @param paymentId paymentId
     * @return QueryOrderResponse
     */
    public QueryOrderResponse queryOrder(String paymentId) {
        return get(UmfUrlUtils.getPaymentSearch(paymentId), QueryOrderResponse.class);
    }


    /**
     * 订单及退费查询
     *
     * @param paymentId paymentId
     * @return SelfPaymentRefundResponse
     */
    public SelfPaymentRefundResponse selfPaymentRefund(String paymentId) {
        return get(UmfUrlUtils.getSelfPaymentRefund(paymentId), SelfPaymentRefundResponse.class);
    }

    /**
     * 退费查询
     *
     * @param refundId refundId
     * @return SelfPaymentRefundResponse
     */
    public SelfPaymentRefundResponse selfRefund(String refundId) {
        return get(UmfUrlUtils.getPaymentRefundSearch(refundId), SelfPaymentRefundResponse.class);
    }
}
