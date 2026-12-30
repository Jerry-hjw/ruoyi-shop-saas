package com.ruoyi.pay.sdk.easylink.model.request;

import com.ruoyi.pay.sdk.easylink.annotation.Signature;
import org.hibernate.validator.constraints.NotEmpty;

/**
 * __REDACTED_BRAND__退款查询请求参数
 *
 * @author Alex.xie
 */
@SuppressWarnings("serial")
public class ElRefundQueryRequest extends ElBaseRequest {

    /**
     * 二级商户PIN
     */
    @NotEmpty
    @Signature
    private String secPin;
    /**
     * 退款单号
     */
    @NotEmpty
    @Signature
    private String orderId;

    public ElRefundQueryRequest(String secPin, String orderId) {
        super();
        this.secPin = secPin;
        this.orderId = orderId;
    }

    public String getSecPin() {
        return secPin;
    }

    public void setSecPin(String secPin) {
        this.secPin = secPin;
    }

    public String getOrderId() {
        return orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    @Override
    public String toString() {
        return "ElRefundQueryRequest [secPin=" + secPin + ", orderId=" + orderId + "]";
    }

}
