package com.ruoyi.pay.sdk.umf.core;


import com.ruoyi.pay.sdk.umf.model.UmfToken;
import com.ruoyi.pay.sdk.umf.model.response.QueryRefundResponse;
import com.ruoyi.pay.sdk.umf.model.response.RefundResponse;
import com.ruoyi.pay.sdk.umf.util.UmfUrlUtils;
import com.umf.api.payments.Refund;

import java.security.PrivateKey;
import java.security.cert.X509Certificate;

/**
 * umf 退款组件
 *
 * @author yuelong.liang
 */
public class RefundApi extends UmfComponent {

    public RefundApi() {
    }

    public RefundApi(PrivateKey privateKey, X509Certificate x509Certificate, UmfToken umfToken) {
        super(privateKey, x509Certificate, umfToken);
    }

    /**
     * 退款
     * {
     * "refund_info":{
     * "mer_reference_id":"1753176072",
     * "amount":{
     * "total":"0.01",
     * "currency":"CNY"
     * },
     * "sub_orders":[
     * {
     * "mer_sub_reference_id": "b59nrj39k",
     * "trans_code": "03223010",
     * "amount":{
     * "total": "0.01",
     * "currency":"CNY"
     * }
     * }
     * ]
     * },
     * notify_url: "http://sss"
     * }
     *
     * @param refund 退款对象
     * @return RefundResponse
     */
    public RefundResponse refund(String paymentId, Refund refund) {
        return post(UmfUrlUtils.getPaymentRefund(paymentId), refund, RefundResponse.class);
    }

    /**
     * 退款查询
     *
     * @param refundId 调用退款接口时返回的 refundId
     * @return RefundResponse: {
     * id: refundId,
     * state: "REFUND_SUCCESS"
     * }
     */
    public QueryRefundResponse refundQuery(String refundId) {
        return get(UmfUrlUtils.getPaymentRefundSearch(refundId), QueryRefundResponse.class);
    }

}
