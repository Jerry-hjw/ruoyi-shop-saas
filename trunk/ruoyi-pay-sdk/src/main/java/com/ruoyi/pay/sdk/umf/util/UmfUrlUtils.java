package com.ruoyi.pay.sdk.umf.util;

import com.ruoyi.pay.sdk.umf.constant.UmfUrlConstant;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * umf url 常量工具类
 *
 * @author yuelong.liang
 */
@Component
public class UmfUrlUtils {

    public static String baseUrl = UmfUrlConstant.BASE_URL_INLAND_PROD;

    @Value("${umf.base.url}")
    public void setBaseUrl(String baseUrl) {
        UmfUrlUtils.baseUrl = baseUrl;
    }

    /**
     * 返回 baseUrl 加上 url
     *
     * @param url url
     * @return baseUrl + url
     */
    public static String format(String url) {
        return baseUrl + url;
    }

    /**
     * 将 url 中的 {...} 替换成指定的内容
     * 并且在 url 前加上 baseUrl
     *
     * @param url     UmfUrlConstant.URL
     * @param content 要替换的内容
     * @return 替换后的 url
     */
    public static String format(String url, String content) {
        return baseUrl + url.substring(0, url.indexOf('{')) + content + url.substring(url.indexOf('}') + 1);
    }

    /**
     * 獲取授权认证地址
     *
     * @return oauth_authorize
     */
    public static String getOauthAuthorize() {
        return baseUrl + UmfUrlConstant.OAUTH_AUTHORIZE;
    }

    /**
     * 获取下单 api 地址
     *
     * @return payment
     */
    public static String getPayment() {
        return baseUrl + UmfUrlConstant.PAYMENTS_PAYMENT;
    }

    /**
     * 获取短信验证码 api 地址
     *
     * @return payment_verify
     */
    public static String getPaymentVerify(String paymentId) {
        return format(UmfUrlConstant.PAYMENTS_PAYMENT_VERIFY, paymentId);
    }

    /**
     * 获取确认支付 api 地址
     *
     * @param paymentId paymentId
     * @return payment_id
     */
    public static String getPaymentExecute(String paymentId) {
        return format(UmfUrlConstant.PAYMENTS_PAYMENT_EXECUTE, paymentId);
    }

    /**
     * 获取订单查询 api 地址，需要 paymentId
     *
     * @param paymentId paymentId
     * @return paymentSearch
     */
    public static String getPaymentSearch(String paymentId) {
        return format(UmfUrlConstant.PAYMENTS_PAYMENT_SEARCH, paymentId);
    }

    /**
     * 获取退款 api 地址
     *
     * @param paymentId 订单 id
     * @return 退款 api 地址
     */
    public static String getPaymentRefund(String paymentId) {
        return format(UmfUrlConstant.PAYMENTS_PAYMENT_REFUND, paymentId);
    }

    /**
     * 获取退款查询 api 地址
     *
     * @param refundId 退款 id
     * @return 退款查询 api 地址
     */
    public static String getPaymentRefundSearch(String refundId) {
        return format(UmfUrlConstant.PAYMENTS_REFUND, refundId);
    }

    /**
     * 获取订单及退款查询 api 地址
     *
     * @param paymentId paymentId
     * @return 地址
     */
    public static String getSelfPaymentRefund(String paymentId) {
        return format(UmfUrlConstant.PAYMENTS_PAYMENT_SELF_PAYMENT_REFUND, paymentId);
    }

    /**
     * 获取银行列表 api 地址
     *
     * @return bankList
     */
    public static String getBankList() {
        return baseUrl + UmfUrlConstant.BANK_LIST;
    }

    /**
     * 获取卡 BIN 查询 api 地址
     *
     * @param encryptCard 加密后的卡号
     * @return api 地址
     */
    public static String getCardbin(String encryptCard) {
        return baseUrl + UmfUrlConstant.CARDBIN + encryptCard;
    }

    /**
     * 获取微信 open_id api 地址
     *
     * @param notifyUrl 通知地址, 交易完成后联动会调用该地址
     * @return api 地址
     */
    public static String getWeChatOpenId(String notifyUrl) {
        return baseUrl + UmfUrlConstant.WE_CHAT_OPEN_ID + notifyUrl;
    }

    /**
     * 获取报关 api 地址
     *
     * @param paymentId paymentId
     * @return 报关地址
     */
    public static String getApplyToCustoms(String paymentId) {
        return format(UmfUrlConstant.APPLY_TO_CUSTOMS, paymentId);
    }

    /**
     * 获取报关状态查询 api 地址
     *
     * @param customsDeclarationId 报关 id, 由调用报关接口返回
     * @return 地址
     */
    public static String getCustomsDeclarations(String customsDeclarationId) {
        return format(UmfUrlConstant.CUSTOMS_DECLARATIONS, customsDeclarationId);
    }

}
