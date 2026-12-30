package com.ruoyi.pay.sdk.umf.util;

import com.umf.api.payments.*;

import java.security.cert.X509Certificate;

/**
 * 联动支付加密 payment 工具类
 *
 * @author yuelong.liang
 */
public class SignPaymentUtils {

    public static void encrypt(Payment payment, X509Certificate certificate) {
        if (payment == null) {
            return;
        }
        encrypt(payment.getPayer(), certificate);
    }

    public static void encrypt(Payer payer, X509Certificate certificate) {
        if (payer == null) {
            return;
        }
        encrypt(payer.getPayerInfo(), certificate);
    }

    public static void encrypt(PayerInfo payerInfo, X509Certificate certificate) {
        if (payerInfo == null) {
            return;
        }
        payerInfo.setPayerName(CipherUtils.encrypt(payerInfo.getPayerName(), certificate));
        // 加密银行卡信息
        encrypt(payerInfo.getBankCard(), certificate);
        // 加密二维码扫描信息
        encrypt(payerInfo.getQrCodeScan(), certificate);
        // 加密微信扫描信息
        encrypt(payerInfo.getWechatInApp(), certificate);
        // 加密微信 app 扫描信息
        encrypt(payerInfo.getWechatInAppWeb(), certificate);
    }

    /**
     * 使用证书对银行卡信息加密
     *
     * @param bankCard    银行卡实体类
     * @param certificate 证书
     */
    public static void encrypt(BankCard bankCard, X509Certificate certificate) {
        if (bankCard == null) {
            return;
        }
        // number
        bankCard.setCardNumber(CipherUtils.encrypt(bankCard.getCardNumber(), certificate));
        // 加密身份证号
        bankCard.setCitizenIdNumber(CipherUtils.encrypt(bankCard.getCitizenIdNumber(), certificate));
        // 加密持卡人姓名
        bankCard.setPayerName(CipherUtils.encrypt(bankCard.getPayerName(), certificate));
        // 加密 cvv2
        bankCard.setCvv2(CipherUtils.encrypt(bankCard.getCvv2(), certificate));
        // 加密有效日期
        bankCard.setValidDate(CipherUtils.encrypt(bankCard.getValidDate(), certificate));
    }

    /**
     * 使用证书加密二维码扫描中的身份证号
     *
     * @param qrCodeScan  二维码扫描实体类
     * @param certificate 证书
     */
    public static void encrypt(QrCodeScan qrCodeScan, X509Certificate certificate) {
        if (qrCodeScan == null) {
            return;
        }
        // 加密身份证号
        qrCodeScan.setCitizenIdNumber(CipherUtils.encrypt(qrCodeScan.getCitizenIdNumber(), certificate));
    }

    /**
     * 使用证书加密微信 app 实体类中的身份证号
     * @param wechatInApp 微信app 实体类
     * @param certificate 证书
     */
    public static void encrypt(WechatInApp wechatInApp, X509Certificate certificate) {
        if (wechatInApp == null) {
            return;
        }
        // 加密微信扫描中的身份证号
        wechatInApp.setCitizenIdNumber(CipherUtils.encrypt(wechatInApp.getCitizenIdNumber(), certificate));
    }

    public static void encrypt(WechatInAppWeb wechatInAppWeb, X509Certificate certificate) {
        if (wechatInAppWeb == null) {
            return;
        }
        wechatInAppWeb.setCitizenIdNumber(CipherUtils.encrypt(wechatInAppWeb.getCitizenIdNumber(), certificate));
    }

}
