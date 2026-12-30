package com.ruoyi.shop.model;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 线下销售及到店付款日结对象 shop_offline_daily_settle
 *
 * @author hojun.wu
 * @date 2022-01-20
 */
@Data
public class ShopPayTypeModel implements Serializable {

    private String currency;

    /**
     * 支付宝
     */
    private BigDecimal alipay;

    /**
     * 微信
     */
    private BigDecimal wechat;

    /**
     * 银行汇款
     */
    private BigDecimal bank;

    /**
     * 联动支付-收银台
     */
    /*private BigDecimal umfDesk;

    *//**
     * 联动支付-微信公众号支付
     *//*
    private BigDecimal umfWxPublic;

    *//**
     * 联动支付-银行卡支付
     *//*
    private BigDecimal umfBankCard;

    *//**
     * 银联UPOP
     *//*
    private BigDecimal __REDACTED_BRAND__;*/

    /**
     * 现金
     */
    private BigDecimal cash;

    /**
     * 银行卡
     */
    private BigDecimal bankCard;

    /**
     * 支票
     */
    private BigDecimal cheque;

    /**
     * ICBCepay
     */
    private BigDecimal icbcEPay;

    /**
     * Mpay
     */
    private BigDecimal mpay;

    /**
     * VISA
     */
    private BigDecimal visa;

    /**
     * MASTER
     */
    private BigDecimal master;

    /**
     * Uepay
     */
    private BigDecimal uePay;

    /**
     * BOCpay
     */
    private BigDecimal bocPay;

    /**
     * 澳門通咭
     */
    private BigDecimal macauPass;

    /**
     * 月結
     */
    private BigDecimal monthly;

    /**
     * 银联
     */
    private BigDecimal unionPay;

}
