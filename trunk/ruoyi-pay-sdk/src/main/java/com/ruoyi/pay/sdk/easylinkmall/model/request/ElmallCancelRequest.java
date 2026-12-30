package com.ruoyi.pay.sdk.easylinkmall.model.request;

import com.ruoyi.pay.sdk.easylinkmall.annotation.Signature;
import org.hibernate.validator.constraints.NotEmpty;

/**
 * __REDACTED_BRAND__退款请求参数
 *
 * @author Ben.
 */
@SuppressWarnings("serial")
public class ElmallCancelRequest extends ElmallBaseRequest {

    /**
     * 商戶訂單編號
     */
//    @NotEmpty
//    @Signature
//    protected String orderId;

    /**
     * 原支付賬單編號
     */
    @NotEmpty
    @Signature
    protected String paymentId;

    /**
     * 通知URL
     */
    @NotEmpty
    @Signature
    protected String callbackUrl;

    /**
     * 持卡人IP
     */
    @NotEmpty
    @Signature
    protected String customerIp;

//    public String getOrderId() {
//        return orderId;
//    }
//
//    public void setOrderId(String orderId) {
//        this.orderId = orderId;
//    }

    public String getPaymentId() {
        return paymentId;
    }

    public void setPaymentId(String paymentId) {
        this.paymentId = paymentId;
    }

    public String getCallbackUrl() {
        return callbackUrl;
    }

    public void setCallbackUrl(String callbackUrl) {
        this.callbackUrl = callbackUrl;
    }

    public String getCustomerIp() {
        return customerIp;
    }

    public void setCustomerIp(String customerIp) {
        this.customerIp = customerIp;
    }


}
