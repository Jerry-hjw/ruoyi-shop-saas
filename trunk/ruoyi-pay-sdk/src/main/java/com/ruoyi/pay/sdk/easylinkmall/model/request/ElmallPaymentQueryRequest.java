package com.ruoyi.pay.sdk.easylinkmall.model.request;

import com.ruoyi.pay.sdk.easylinkmall.annotation.Signature;
import org.hibernate.validator.constraints.NotEmpty;


/**
 * __REDACTED_BRAND__网关前台交易信息查询请求参数
 *
 * @author zhengyu
 */
@SuppressWarnings("serial")
public class ElmallPaymentQueryRequest extends ElmallBaseRequest {


    /**
     * 商戶交易編號
     */
    @NotEmpty
    @Signature
    private String orderNumber;

    /**
     * 支付訂單號
     */
    @Signature
    private String paymentId;

    /**
     * 商戶保留域
     */
    @Signature
    private String merReserved;

    public String getOrderNumber() {
        return orderNumber;
    }

    public void setOrderNumber(String orderNumber) {
        this.orderNumber = orderNumber;
    }

    public String getPaymentId() {
        return paymentId;
    }

    public void setPaymentId(String paymentId) {
        this.paymentId = paymentId;
    }

    public String getMerReserved() {
        return merReserved;
    }

    public void setMerReserved(String merReserved) {
        this.merReserved = merReserved;
    }

}
