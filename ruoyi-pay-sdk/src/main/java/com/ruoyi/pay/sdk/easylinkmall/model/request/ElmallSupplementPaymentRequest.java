package com.ruoyi.pay.sdk.easylinkmall.model.request;

import com.ruoyi.pay.sdk.easylinkmall.annotation.Signature;
import com.ruoyi.pay.sdk.easylinkmall.model.request.ElmallBaseRequest;
import org.hibernate.validator.constraints.NotEmpty;

/**
 * __REDACTED_BRAND__ 真实性材料补充接口请求参数
 *
 * @author zhengyu
 */
@SuppressWarnings("serial")
public class ElmallSupplementPaymentRequest extends ElmallBaseRequest {
    /**
     * pin 码
     */
    @NotEmpty
    @Signature
    private String pin;
    /**
     * second pin 码
     */
    @NotEmpty
    @Signature
    private String secPin;
    /**
     * 商户订单编号
     */
    @NotEmpty
    @Signature
    private String orderId;
    /**
     * 物流公司名称
     */
    @NotEmpty
    @Signature
    private String logisticsCompanyName;
    /**
     * 物流单号
     */
    @NotEmpty
    @Signature
    private String logisticsOrderNumber;
    /**
     * 商戶保留域
     */
    @NotEmpty
    private String merReserved;

    public String getPin() {
        return pin;
    }

    public void setPin(String pin) {
        this.pin = pin;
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

    public String getLogisticsCompanyName() {
        return logisticsCompanyName;
    }

    public void setLogisticsCompanyName(String logisticsCompanyName) {
        this.logisticsCompanyName = logisticsCompanyName;
    }

    public String getLogisticsOrderNumber() {
        return logisticsOrderNumber;
    }

    public void setLogisticsOrderNumber(String logisticsOrderNumber) {
        this.logisticsOrderNumber = logisticsOrderNumber;
    }

    public String getMerReserved() {
        return merReserved;
    }

    public void setMerReserved(String merReserved) {
        this.merReserved = merReserved;
    }

    @Override
    public String toString() {
        return "ElSupplementPaymentRequest [pin=" + pin + ", secPin=" + secPin + ", orderId=" + orderId
                + ", logisticsCompanyName=" + logisticsCompanyName + ", logisticsOrderNumber=" + logisticsOrderNumber
                + ", merReserved=" + merReserved + ", signature=" + signature + "]";
    }

}
