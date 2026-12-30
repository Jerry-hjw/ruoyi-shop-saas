package com.ruoyi.pay.sdk.easylinkmall.model.response;

import com.ruoyi.pay.sdk.easylinkmall.annotation.Signature;
import org.hibernate.validator.constraints.NotEmpty;

import java.io.Serializable;
import java.util.Map;

/**
 * __REDACTED_BRAND__支付响应参数
 *
 * @author Ben.
 */
@SuppressWarnings("serial")
public class ElmallPayResponse implements Serializable {

    private String html;

    /**
     * 賬單編號
     */
    @NotEmpty
    @Signature
    private String paymentId;

    /**
     * 響應碼
     */
    @NotEmpty
    @Signature
    private String respCode;

    /**
     * 響應碼描述
     */
    @NotEmpty
    @Signature
    private String respMsg;

    /**
     * 交易狀態
     */
    @NotEmpty
    @Signature
    private String status;

    /**
     * 支付渠道URL
     */
    @NotEmpty
    @Signature
    private String url;



    /**
     * 支付渠道信息
     */
    @NotEmpty
    @Signature
    private Map<String, String> formData;

    public String getPaymentId() {
        return paymentId;
    }

    public void setPaymentId(String paymentId) {
        this.paymentId = paymentId;
    }

    public String getRespCode() {
        return respCode;
    }

    public void setRespCode(String respCode) {
        this.respCode = respCode;
    }

    public String getRespMsg() {
        return respMsg;
    }

    public void setRespMsg(String respMsg) {
        this.respMsg = respMsg;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public Map<String, String> getFormData() {
        return formData;
    }

    public void setFormData(Map<String, String> formData) {
        this.formData = formData;
    }

    public String getHtml() {
        return html;
    }

    public void setHtml(String html) {
        this.html = html;
    }

    @Override
    public String toString() {
        return "ElPayResponse [paymentId=" + paymentId + ", respCode=" + respCode + ", respMsg=" + respMsg + ", status="
                + status + ", url=" + url + ", formData=" + formData + "]";
    }
}
