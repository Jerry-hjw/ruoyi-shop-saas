package com.ruoyi.pay.sdk.easylink.model.request;

import com.ruoyi.pay.sdk.easylink.annotation.Signature;
import org.hibernate.validator.constraints.NotEmpty;

/**
 * __REDACTED_BRAND__查询请求参数
 *
 * @author Ben.
 */
@SuppressWarnings("serial")
public class ElQueryRequest extends ElBaseRequest {

    /**
     * 賬單編號
     */
    @NotEmpty
    @Signature
    private String paymentId;

    public ElQueryRequest(String paymentId) {
        super();
        this.paymentId = paymentId;
    }

    public String getPaymentId() {
        return paymentId;
    }

    public void setPaymentId(String paymentId) {
        this.paymentId = paymentId;
    }

    @Override
    public String toString() {
        return "ElQueryRequest [paymentId=" + paymentId + "]";
    }

}
