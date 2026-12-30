package com.ruoyi.pay.sdk.easylinkmall.model.request;

import com.ruoyi.pay.sdk.easylinkmall.annotation.Signature;
import org.hibernate.validator.constraints.NotEmpty;

/**
 * __REDACTED_BRAND__支付请求参数
 *
 * @author Ben.
 */
@SuppressWarnings("serial")
public class ElmallPayRequest extends ElmallBaseRequest {

        /**
         * 通知URL
         */
        @NotEmpty
        @Signature
        private String backEndUrl;

        /**
         * 返回URL
         */
        @NotEmpty
        @Signature
        private String frontEndUrl;

        /**
         * 交易开始时间
         * 订单生成时间，格式为
         * yyyyMMddHHmmss，如 2009 年 12 月 25
         * 日 9 点 10 分 10 秒表示为
         * 20091225091010
         */
        @NotEmpty
        @Signature
        private String orderTime;

        /**
         * 商户交易编号
         */
        @NotEmpty
        @Signature
        private String orderNumber;

        /**
         * 銀行編碼
         */
        @Signature
        private String bankNumber;
        /**
         * 交易方式
         * 当此字段值为空时，按系统配置显示支付方式。
         * gnete_personal:网付通（个人）
         * gnete_company:网付通（企业）
         * upop:银联在线支付
         * recharge:来款充值
         */
        @Signature
        private String paymentMode;
        /**
         * 交易金额
         * 注：交易金額以分為單位，如下：
         * 100=1.0元
         * 1000=10.0元
         */
        @NotEmpty
        @Signature
        private String transAmount;

        /**
         * 交易币种
         * CNY:人民幣
         * HKD:港幣
         * USD:美元
         */
        @NotEmpty
        @Signature
        private String transCurrency;

        /**
         * 交易超时时间
         * 订单生成时间，格式为
         * yyyyMMddHHmmss，如 2009 年 12 月 25
         * 日 9 点 10 分 10 秒表示为
         * 20091225091010
         */
        @Signature
        private String transTimeout;

        /**
         * 持卡人IP
         */
        @NotEmpty
        @Signature
        private String customerIp;

        /**
         * 商户保留域
         */
        @Signature
        private String merReserved;

        /**
         * 风险信息
         */
        @Signature
        private String riskRateInfo;

        public String getBackEndUrl() {
            return backEndUrl;
        }

        public void setBackEndUrl(String backEndUrl) {
            this.backEndUrl = backEndUrl;
        }

        public String getFrontEndUrl() {
            return frontEndUrl;
        }

        public void setFrontEndUrl(String frontEndUrl) {
            this.frontEndUrl = frontEndUrl;
        }

        public String getOrderTime() {
            return orderTime;
        }

        public void setOrderTime(String orderTime) {
            this.orderTime = orderTime;
        }

        public String getOrderNumber() {
            return orderNumber;
        }

        public void setOrderNumber(String orderNumber) {
            this.orderNumber = orderNumber;
        }

        public String getBankNumber() {
            return bankNumber;
        }

        public void setBankNumber(String bankNumber) {
            this.bankNumber = bankNumber;
        }

        public String getTransAmount() {
            return transAmount;
        }

        public void setTransAmount(String transAmount) {
            this.transAmount = transAmount;
        }

        public String getTransCurrency() {
            return transCurrency;
        }

        public void setTransCurrency(String transCurrency) {
            this.transCurrency = transCurrency;
        }

        public String getTransTimeout() {
            return transTimeout;
        }

        public void setTransTimeout(String transTimeout) {
            this.transTimeout = transTimeout;
        }

        public String getCustomerIp() {
            return customerIp;
        }

        public void setCustomerIp(String customerIp) {
            this.customerIp = customerIp;
        }

        public String getMerReserved() {
            return merReserved;
        }

        public void setMerReserved(String merReserved) {
            this.merReserved = merReserved;
        }

        public String getRiskRateInfo() {
            return riskRateInfo;
        }

        public void setRiskRateInfo(String riskRateInfo) {
            this.riskRateInfo = riskRateInfo;
        }

        public String getPaymentMode() {
            return paymentMode;
        }

        public void setPaymentMode(String paymentMode) {
            this.paymentMode = paymentMode;
        }

    @Override
    public String toString() {
        return "ElmallPayRequest{" +
                "version='" + version + '\'' +
                ", charset='" + charset + '\'' +
                ", signMethod='" + signMethod + '\'' +
                ", signature='" + signature + '\'' +
                ", merId='" + merId + '\'' +
                ", backEndUrl='" + backEndUrl + '\'' +
                ", frontEndUrl='" + frontEndUrl + '\'' +
                ", orderTime='" + orderTime + '\'' +
                ", orderNumber='" + orderNumber + '\'' +
                ", bankNumber='" + bankNumber + '\'' +
                ", paymentMode='" + paymentMode + '\'' +
                ", transAmount='" + transAmount + '\'' +
                ", transCurrency='" + transCurrency + '\'' +
                ", transTimeout='" + transTimeout + '\'' +
                ", customerIp='" + customerIp + '\'' +
                ", merReserved='" + merReserved + '\'' +
                ", riskRateInfo='" + riskRateInfo + '\'' +
                '}';
    }
}
