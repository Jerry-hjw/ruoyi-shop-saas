package com.ruoyi.pay.sdk.easylink.model.request;

import com.ruoyi.pay.sdk.easylink.annotation.Signature;
import org.hibernate.validator.constraints.NotEmpty;

/**
 * __REDACTED_BRAND__支付请求参数
 *
 * @author Ben.
 */
@SuppressWarnings("serial")
public class ElPayRequest extends ElBaseRequest {

    /**
     * PIN碼
     */
    @NotEmpty
    @Signature
    private String pin;

    /**
     * SecondPin碼
     */
    @NotEmpty
    @Signature
    private String secPin;

    /**
     * 交易金額 保留兩位小數。如提交的金額超過兩位小數，將進行四舍五入處理。
     */
    @NotEmpty
    @Signature
    private String amount;

    /**
     * 訂單生成日期 格式：yyyy-MM-dd HH:mm:ss
     */
    @NotEmpty
    @Signature
    private String orderCreateTime;

    /**
     * 商戶訂單編號
     */
    @NotEmpty
    @Signature
    private String orderId;

    /**
     * 通知URL 此字段必須符合URL格式
     */
    @NotEmpty
    @Signature
    private String callbackUrl;

    /**
     * 返回URL 當持卡人支付完成，最終跳轉的商戶頁面
     */
    @NotEmpty
    @Signature
    private String frontendUrl;

    /**
     * 渠道編號 商戶可使用的渠道編號
     */
    @NotEmpty
    @Signature
    private String channel;

    /**
     * 持卡人IP
     */
    @NotEmpty
    @Signature
    private String customerIp;

    /**
     * 持卡人卡號
     */
    //@NotEmpty
    private String merchantCardNumber;

    /**
     * 銀行代碼
     */
    private String bankId;

    /**
     * 商戶保留域 此欄位使用Json封裝，需要進行Url Encode處理。編碼格式為UTF-8。
     */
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

    public String getAmount() {
        return amount;
    }

    public void setAmount(String amount) {
        this.amount = amount;
    }

    public String getOrderCreateTime() {
        return orderCreateTime;
    }

    public void setOrderCreateTime(String orderCreateTime) {
        this.orderCreateTime = orderCreateTime;
    }

    public String getOrderId() {
        return orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    public String getCallbackUrl() {
        return callbackUrl;
    }

    public void setCallbackUrl(String callbackUrl) {
        this.callbackUrl = callbackUrl;
    }

    public String getFrontendUrl() {
        return frontendUrl;
    }

    public void setFrontendUrl(String frontendUrl) {
        this.frontendUrl = frontendUrl;
    }

    public String getChannel() {
        return channel;
    }

    public void setChannel(String channel) {
        this.channel = channel;
    }

    public String getCustomerIp() {
        return customerIp;
    }

    public void setCustomerIp(String customerIp) {
        this.customerIp = customerIp;
    }

    public String getMerchantCardNumber() {
        return merchantCardNumber;
    }

    public void setMerchantCardNumber(String merchantCardNumber) {
        this.merchantCardNumber = merchantCardNumber;
    }

    public String getBankId() {
        return bankId;
    }

    public void setBankId(String bankId) {
        this.bankId = bankId;
    }

    public String getMerReserved() {
        return merReserved;
    }

    public void setMerReserved(String merReserved) {
        this.merReserved = merReserved;
    }

    @Override
    public String toString() {
        return "ElPayRequest [pin=" + pin + ", secPin=" + secPin + ", amount=" + amount + ", orderCreateTime="
                + orderCreateTime + ", orderId=" + orderId + ", callbackUrl=" + callbackUrl + ", frontendUrl="
                + frontendUrl + ", channel=" + channel + ", customerIp=" + customerIp + ", merchantCardNumber="
                + merchantCardNumber + ", bankId=" + bankId + ", merReserved=" + merReserved + "]";
    }

}
