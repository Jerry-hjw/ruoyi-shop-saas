package com.ruoyi.pay.sdk.easylink.model.request;

import com.ruoyi.pay.sdk.easylink.annotation.Signature;
import org.hibernate.validator.constraints.NotEmpty;


/**
 * __REDACTED_BRAND__交易信息查询请求参数
 *
 * @author wenqiang.li
 */
@SuppressWarnings("serial")
public class ElPaymentQueryRequest extends ElBaseRequest {

    /**
     * 商戶訂單編號
     */
    @NotEmpty
    @Signature
    private String orderId;

    /**
     * secPIN碼
     */
    @NotEmpty
    @Signature
    private String secPin;

    public String getOrderId() {
        return orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    public String getSecPin() {
        return secPin;
    }

    public void setSecPin(String secPin) {
        this.secPin = secPin;
    }

    @Override
    public String toString() {
        return "ElPaymentQueryRequest [orderId=" + orderId + ", secPin=" + secPin + "]";
    }

}
