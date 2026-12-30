package com.ruoyi.pay.sdk.easylinkmall.model.response;

import org.hibernate.validator.constraints.NotEmpty;

/**
 * __REDACTED_BRAND__交易信息查询响应参数
 *
 * @author wenqiang.li
 */
@SuppressWarnings("serial")
public class ElmallPaymentQueryResponse extends ElmallBaseResponse {

    /**
     * 商戶訂單編號
     */
    @NotEmpty
    private String orderId;

    /**
     * 退款系统追踪号
     */
    @NotEmpty
    private String traceNumber;

    /**
     * 退款狀態
     */
    @NotEmpty
    private String status;

    public String getOrderId() {
        return orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    public String getTraceNumber() {
        return traceNumber;
    }

    public void setTraceNumber(String traceNumber) {
        this.traceNumber = traceNumber;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return "ElPaymentQueryResponse [orderId=" + orderId + ", traceNumber=" + traceNumber + ", status=" + status
                + "]";
    }

}
