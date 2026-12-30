package com.ruoyi.pay.sdk.easylink.model.response;

import org.hibernate.validator.constraints.NotEmpty;

/**
 * __REDACTED_BRAND__查询响应参数
 *
 * @author Ben.
 */
@SuppressWarnings("serial")
public class ElQueryResponse extends ElBaseResponse {

    /**
     * 賬單編號
     */
    @NotEmpty
    private String paymentId;

    /**
     * 賬單狀態
     */
    @NotEmpty
    private String status;

    /**
     * 交易狀態
     */
    @NotEmpty
    private String lastStatus;

    /**
     * 最後交易類型
     */
    @NotEmpty
    private String lastTransType;

    /**
     * 第三方渠道狀態
     */
    private String queryResult;

    public String getPaymentId() {
        return paymentId;
    }

    public void setPaymentId(String paymentId) {
        this.paymentId = paymentId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getLastStatus() {
        return lastStatus;
    }

    public void setLastStatus(String lastStatus) {
        this.lastStatus = lastStatus;
    }

    public String getLastTransType() {
        return lastTransType;
    }

    public void setLastTransType(String lastTransType) {
        this.lastTransType = lastTransType;
    }

    public String getQueryResult() {
        return queryResult;
    }

    public void setQueryResult(String queryResult) {
        this.queryResult = queryResult;
    }

    @Override
    public String toString() {
        return "ElQueryResponse [paymentId=" + paymentId + ", status=" + status + ", lastStatus=" + lastStatus
                + ", lastTransType=" + lastTransType + ", queryResult=" + queryResult + "]";
    }

}
