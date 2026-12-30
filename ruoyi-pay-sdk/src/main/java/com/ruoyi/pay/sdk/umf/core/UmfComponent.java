package com.ruoyi.pay.sdk.umf.core;


import com.ruoyi.pay.sdk.umf.model.UmfToken;
import com.ruoyi.pay.sdk.umf.model.response.Response;
import com.ruoyi.pay.sdk.umf.util.GsonUtils;
import com.ruoyi.pay.sdk.umf.util.HttpUtils;
import com.ruoyi.pay.sdk.umf.util.JsonUtils;
import com.ruoyi.pay.sdk.umf.util.SignUtils;
import com.umf.api.payments.Payment;
import com.umf.api.payments.enums.PaymentMethod;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.security.PrivateKey;
import java.security.cert.X509Certificate;

/**
 * umf 基础组件
 *
 * @author yuelong.liang
 */
public abstract class UmfComponent {

    private Logger logger = LoggerFactory.getLogger(this.getClass());

    protected PrivateKey privateKey;

    protected X509Certificate x509Certificate;

    private UmfToken umfToken;

    public UmfComponent() {
    }

    public UmfComponent(PrivateKey privateKey, X509Certificate x509Certificate, UmfToken umfToken) {
        this.privateKey = privateKey;
        this.x509Certificate = x509Certificate;
        this.umfToken = umfToken;
    }

    /**
     * 生成 payment 的 json 签名信息
     *
     * @param payment payment 对象
     * @return 签名信息
     */
    public String signature(Payment payment) {
        return signature(JsonUtils.toJson(payment));
    }

    /**
     * 生成签名信息
     *
     * @param json json
     * @return 签名
     */
    public final String signature(String json) {
        return SignUtils.sign(privateKey, json);
    }

    /**
     * 验证签名
     *
     * @param sign 签名
     * @param data 数据
     * @return 验证是否成功
     */
    public final boolean verifySignature(String sign, String data) {
        return SignUtils.verify(x509Certificate, sign, data);
    }

    public final boolean verifySignature(String sign, Object data) {
        return SignUtils.verify(x509Certificate, sign, GsonUtils.objectToJson(data));
    }

    public <T extends Response> T get(String url, Class<T> tClass) {
        logger.info("Send Request, Url: {}", url + ", token:" + umfToken.getToken());
        String response = HttpUtils.doGet(url, umfToken.getToken());
        logger.info("Response Json: {} ", response);
        return validSignature(response, tClass);
    }

    public <T extends Response> T post(String url, Object obj, Class<T> tClass) {
        String json = JsonUtils.toJson(obj);
        return this.post(url, json, tClass);
    }

    public <T extends Response> T post(String url, String json, Class<T> tClass) {
        logger.info("======================================Send Request, Url: {}, Json: {}", url, json);
        String sign = SignUtils.sign(privateKey, json);
        logger.info("Signature: " + sign);
//		umfToken.setToken("__REDACTED_TOKEN__");
        String response = HttpUtils.doPost(url, json, umfToken.getToken(), sign);
        logger.info("======================================Response Json: {} ", response);
        T t = validSignature(response, tClass);
        t.setOriginRequest(json);
        return t;
    }

    private <T extends Response> T validSignature(String response, Class<T> tClass) {
        T result = JsonUtils.fromJson(response, tClass);
        result.setOriginResponse(response);
        // 只在请求成功时需要验证签名
        if (result.isSuccess()) {
            SignUtils.verify(x509Certificate, result.getMeta().getSign(), response);
        }
        return result;
    }

    /**
     * 是否为银行卡支付
     *
     * @param payment payment
     * @return 是否为银行卡支付
     */
    public boolean isBankCardPay(Payment payment) {
        return PaymentMethod.CREDIT_CARD.equals(payment.getPayer().getPaymentMethod()) || PaymentMethod.DEBIT_CARD.equals(payment.getPayer().getPaymentMethod());
    }

    public PrivateKey getPrivateKey() {
        return privateKey;
    }

    public void setPrivateKey(PrivateKey privateKey) {
        this.privateKey = privateKey;
    }

    public X509Certificate getX509Certificate() {
        return x509Certificate;
    }

    public void setX509Certificate(X509Certificate x509Certificate) {
        this.x509Certificate = x509Certificate;
    }

    public UmfToken getUmfToken() {
        return umfToken;
    }

    public void setUmfToken(UmfToken umfToken) {
        this.umfToken = umfToken;
    }
}
