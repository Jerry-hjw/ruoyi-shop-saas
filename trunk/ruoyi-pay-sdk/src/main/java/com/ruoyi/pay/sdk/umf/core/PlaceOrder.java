package com.ruoyi.pay.sdk.umf.core;


import com.ruoyi.pay.sdk.umf.core.build.PaymentBuilder;
import com.ruoyi.pay.sdk.umf.model.BankCode;
import com.ruoyi.pay.sdk.umf.model.UmfToken;
import com.ruoyi.pay.sdk.umf.model.response.PlaceOrderResponse;
import com.ruoyi.pay.sdk.umf.util.GsonUtils;
import com.ruoyi.pay.sdk.umf.util.SignPaymentUtils;
import com.ruoyi.pay.sdk.umf.util.UmfUrlUtils;
import com.umf.api.payments.BankCard;
import com.umf.api.payments.Order;
import com.umf.api.payments.Payment;
import com.umf.api.payments.RiskInfo;
import com.umf.api.payments.enums.BusinessType;
import com.umf.api.payments.enums.InterfaceType;
import com.umf.api.payments.enums.PaymentMethod;
import org.springframework.beans.BeanUtils;

import java.security.PrivateKey;
import java.security.cert.X509Certificate;

/**
 * 下单组件
 *
 * @author yuelong.liang
 */
public class PlaceOrder extends UmfComponent {

    public PlaceOrder() {
    }

    public PlaceOrder(PrivateKey privateKey, X509Certificate x509Certificate, UmfToken umfToken) {
        super(privateKey, x509Certificate, umfToken);
    }

    /**
     * 下单
     *
     * @param payment payment
     * @return PlaceOrderResponse
     */
    public PlaceOrderResponse placeOrder(Payment payment) {
        // 加密敏感数据会影响原对象, 复制一个
        Payment newPayment = new Payment();
        BeanUtils.copyProperties(payment, newPayment);
        // 加密敏感数据
        SignPaymentUtils.encrypt(payment, x509Certificate);
        return post(UmfUrlUtils.getPayment(), newPayment, PlaceOrderResponse.class);
    }

    /**
     * B2C 银行直连
     * 会对 payment 的内容进行加密, 会修改当前 payment 对象
     *
     * @param payment payment
     * @return PlaceOrderResponse
     */
    /**
     * @param phone     手机号
     * @param bankCard  银行卡
     * @param bankCode  银行编码
     * @param order     订单
     * @param notifyUrl 通知地址
     * @param riskInfo  风险信息？
     * @return PlaceOrderResponse
     */
    public PlaceOrderResponse placeOrderByDirectToBank(String phone, BankCard bankCard, BankCode bankCode, Order order, String retUrl, String notifyUrl, RiskInfo riskInfo) {
        Payment payment = PaymentBuilder.ofBank(phone, bankCard, bankCode, order, notifyUrl, retUrl, riskInfo).build();
        payment.setRetUrl(retUrl);
        payment.getPayer().setPaymentMethod(PaymentMethod.NOT_APPLICABLE);
        payment.getPayer().setInterfaceType(InterfaceType.DIRECT_TO_BANK);
        return placeOrder(payment);
    }

    /**
     * 收银台支付
     * 会对 payment 的内容进行加密, 会修改当前 payment 对象
     *
     * @param payment payment
     * @return PlaceOrderResponse
     */
    public PlaceOrderResponse placeOrderByCashierDesk(Payment payment) {
        payment.getPayer().setPaymentMethod(PaymentMethod.NOT_APPLICABLE);
        payment.getPayer().setInterfaceType(InterfaceType.SERVER_TO_WEB);
        return placeOrder(payment);
    }

    /**
     * 收银台支付
     *
     * @param order     订单对象
     * @param notifyUrl 后台通知地址
     * @param retUrl    前台通知地址-用户在联动支付完成后会跳转到该地址
     * @param riskInfo  风险信息
     * @return PlaceOrderResponse
     */
    public PlaceOrderResponse placeOrderByCashierDesk(Order order, String notifyUrl, String retUrl, RiskInfo riskInfo) {
        Payment payment = PaymentBuilder.ofCashierDesk(order, notifyUrl, retUrl, riskInfo).build();
        return this.post(UmfUrlUtils.getPayment(), payment, PlaceOrderResponse.class);
    }

    /**
     * 微信扫码支付
     * 会对 payment 的内容进行加密, 会修改当前 payment 对象
     *
     * @param name            姓名
     * @param phone           手机号
     * @param citizenIdNumber 身份证号
     * @param order           订单
     * @param notifyUrl       通知地址
     * @param riskInfo        风险信息
     * @return PlaceOrderResponse
     */
    public PlaceOrderResponse placeOrderByWeChatScan(String name, String phone, String citizenIdNumber, Order order, String notifyUrl, RiskInfo riskInfo) {
        Payment payment = PaymentBuilder.ofWxScanCode(name, phone, citizenIdNumber, order, notifyUrl, riskInfo).build();
        payment.getPayer().setInterfaceType(InterfaceType.SERVER_TO_SERVER);
        // 加密敏感数据
        SignPaymentUtils.encrypt(payment, x509Certificate);
        // 将二维码扫描的 citizen_id_type 所对应的字段改为 1
        // 原因为联动 api 接口接收的是 1 ,但json后直接 set 该对象字段的是枚举值,数据检验不能通过
        String json = GsonUtils.objectToJson(payment);
        return post(UmfUrlUtils.getPayment(), json.replaceFirst("IDENTITY_CARD", "1"), PlaceOrderResponse.class);
    }

    /**
     * 支付宝扫码下单
     * 会对 payment 的内容进行加密, 会修改当前 payment 对象
     *
     * @param name            姓名
     * @param phone           手机号
     * @param citizenIdNumber 身份证号
     * @param order           订单
     * @param notifyUrl       通知地址
     * @param riskInfo        风险信息
     */
    public PlaceOrderResponse placeOrderByAliPayScan(String name, String phone, String citizenIdNumber, Order order, String notifyUrl, RiskInfo riskInfo) {
        Payment payment = PaymentBuilder.ofAliScanCode(name, phone, citizenIdNumber, order, notifyUrl, riskInfo).build();
        return placeOrder(payment);
    }

    /**
     * 微信 H5 支付
     * 会对 payment 的内容进行加密, 会修改当前 payment 对象
     *
     * @param payment payment
     * @return PlaceOrderResponse
     */
    public PlaceOrderResponse placeOrderByWeChatH5(Payment payment) {
//        payment.getPayer().setPaymentMethod(PaymentMethod.WECHAT_WEB);
        payment.getPayer().setPaymentMethod(PaymentMethod.WECHAT_H5);
        payment.getPayer().setInterfaceType(InterfaceType.SERVER_TO_SERVER);
        return placeOrder(payment);
    }

    /**
     * 支付宝 H5 支付
     * 会对 payment 的内容进行加密, 会修改当前 payment 对象
     *
     * @param payment payment
     * @return PlaceOrderResponse
     */
    public PlaceOrderResponse placeOrderByAliPayH5(Payment payment) {
//        payment.getPayer().setPaymentMethod(PaymentMethod.ALIPAY_H5);
        payment.getPayer().setInterfaceType(InterfaceType.SERVER_TO_SERVER);
        return placeOrder(payment);
    }

    /**
     * 微信公众号支付
     * 会对 payment 的内容进行加密, 会修改当前 payment 对象
     * 需要 open_id
     * open_id 所在字段：payment.payer.payerInfo.wechatInAppWeb.openId
     *
     * @param payment payment
     * @return PlaceOrderResponse
     */
    public PlaceOrderResponse placeOrderByWeChatWeb(Payment payment) {
        payment.getPayer().setPaymentMethod(PaymentMethod.WECHAT_WEB);
        payment.getPayer().setInterfaceType(InterfaceType.SERVER_TO_SERVER);
        return placeOrder(payment);
    }

    /**
     * 微信 app 支付
     * 会对 payment 的内容进行加密, 会修改当前 payment 对象
     *
     * @param payment payment
     * @return PlaceOrderResponse
     */
    public PlaceOrderResponse placeOrderByWeChatApp(Payment payment) {
        payment.getPayer().setPaymentMethod(PaymentMethod.WECHAT_IN_APP);
        payment.getPayer().setInterfaceType(InterfaceType.SERVER_TO_SERVER);
        return placeOrder(payment);
    }

    /**
     * 微信小程序支付
     * 会对 payment 的内容进行加密, 会修改当前 payment 对象
     *
     * @param payment payment
     * @return PlaceOrderResponse
     */
    public PlaceOrderResponse placeOrderByWeChatMp(Payment payment) {
//        payment.getPayer().setPaymentMethod(PaymentMethod.WECHAT_IN_APP);
        payment.getPayer().setInterfaceType(InterfaceType.SERVER_TO_SERVER);
        return placeOrder(payment);
    }

    /**
     * 银行卡支付
     *
     * @param payment payment
     * @return PlaceOrderResponse
     */
    public PlaceOrderResponse placeOrderByBankCard(Payment payment) {
        return placeOrder(payment);
    }

    /**
     * 信用卡支付
     * 会对 payment 的内容进行加密, 会修改当前 payment 对象
     * 需要支付人银行卡信息，需要发送验证码等
     *
     * @param payment payment
     * @return PlaceOrderResponse
     */
    public PlaceOrderResponse placeOrderByCreditCard(Payment payment) {
        payment.getPayer().setBusinessType(BusinessType.B2C);
        payment.getPayer().setPaymentMethod(PaymentMethod.CREDIT_CARD);
        payment.getPayer().setInterfaceType(InterfaceType.SERVER_TO_SERVER);
        SignPaymentUtils.encrypt(payment, x509Certificate);
        String json = GsonUtils.objectToJson(payment);
        return post(UmfUrlUtils.getPayment(), json, PlaceOrderResponse.class);
    }

    /**
     * 借记卡支付
     * 会对 payment 的内容进行加密, 会修改当前 payment 对象
     * 需要支付人银行卡信息，需要发送验证码等
     *
     * @param payment payment
     * @return PlaceOrderResponse
     */
    public PlaceOrderResponse placeOrderByDebitCard(Payment payment) {
        payment.getPayer().setPaymentMethod(PaymentMethod.DEBIT_CARD);
        payment.getPayer().setInterfaceType(InterfaceType.SERVER_TO_SERVER);
        payment.getPayer().setBusinessType(BusinessType.B2C);
        return placeOrder(payment);
    }

    /**
     * 调用 umf 发送短信验证码接口
     * 调用前需要先下单，获得 paymentId
     * 将其 set 进 Payment 对象的 id 属性
     *
     * @param payment payment
     * @return Response
     */
    public PlaceOrderResponse smsVerify(Payment payment) {
        SignPaymentUtils.encrypt(payment, x509Certificate);
        return post(UmfUrlUtils.getPaymentVerify(payment.getId()), payment, PlaceOrderResponse.class);
    }

    /**
     * 确认支付接口
     * 通知 umf 该 payment 已支付
     *
     * @param payment payment
     * @return 确认支付接口
     */
    public PlaceOrderResponse execute(Payment payment) {
        // payment.encrypt(umfApi.getX509Certificate());
        SignPaymentUtils.encrypt(payment, x509Certificate);
        return post(UmfUrlUtils.getPaymentExecute(payment.getId()), payment, PlaceOrderResponse.class);
    }
}
