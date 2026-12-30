package com.ruoyi.shop.model;

import lombok.Data;

/**
 * 用于订单配置
 */
@Data
public class OrderSettingModel {

    //秒杀订单超时配置
    private String seckill;

    //正常订单超时配置
    private String normal;

    //发货自动完成时间配置
    private String delivery;

    //退款期设置
    private String refundPeriod;

    // 收货后可以进行退款的时间配置（国内仓）
    private String complete;

    // 收货后可以进行退款的时间配置（海外仓）
    private String overseasComplete;

    //购物车加购物上限数量
    private String shopping;

    /**
     * 国内仓订单金额超过设置的限额需要先进行实名认证才能下单
     */
    private String domesticAuthOrderAmount;

    /**
     * 海外仓订单金额超过设置的限额需要先进行实名认证才能下单
     */
    private String overseasAuthOrderAmount;

    /**
     * 订单金额需要超过设置的限额才能选择银行汇款这种支付方式
     */
    private String bankTransferLimitAmount;

    private String bondedMaxAmount;

    private String domesticMaxAmount;

    private String overseasMaxAmount;

    private String bankOrderMaxTime;

    private String selfQrcodeMaxTime;

    private String distributorProfitMax;

    private String refundMaxBack;

    private String selfOrderTake;

    private String selfOrderOut;

    private String selfOrderInvalid;

    private String secondDistributorProfitPercent;

    private String distributorDefaultProfitPercent;

}
