package com.ruoyi.pay.sdk.easylinkmall.model.response;

import org.hibernate.validator.constraints.NotEmpty;

/**
 * __REDACTED_BRAND__退款响应参数
 *
 * @author wenqiang.li
 */
@SuppressWarnings("serial")
public class ElmallCancelResponse extends ElmallBaseResponse {

    /**
     * 賬單編號
     */
    @NotEmpty
    private String paymentId;

    /**
     * 退款系统追踪号
     */
    @NotEmpty
    private String traceNumber;

    public String getPaymentId() {
        return paymentId;
    }

    public void setPaymentId(String paymentId) {
        this.paymentId = paymentId;
    }

    public String getTraceNumber() {
        return traceNumber;
    }

    public void setTraceNumber(String traceNumber) {
        this.traceNumber = traceNumber;
    }

    @Override
    public String toString() {
        return "ElRefundResponse [paymentId=" + paymentId + ", traceNumber=" + traceNumber + "]";
    }

}
