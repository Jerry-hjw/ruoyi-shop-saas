package com.ruoyi.shop.model;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class Profit2 {

    /**
     * 进货款
     */
    private BigDecimal paymentForGoods;

    /**
     * 总利润（平台利润 + 分销商利润）
     */
    private BigDecimal totalProfit;

    /**
     * 平台利润
     */
    private BigDecimal platformProfit;

    /**
     * 二级分销商利润
     */
    private BigDecimal secondAgentProfit;

    /**
     * 积分抵扣金额
     */
    private BigDecimal integrationAmount;

    /**
     * 优惠券抵扣金额
     */
    private BigDecimal couponAmount;

    /**
     * 运费券抵扣金额
     */
    private BigDecimal shippingCouponAmount;

    /**
     * 运费
     */
    private BigDecimal shippingProfit;

    /**
     * 税费
     */
    private BigDecimal totalTax;

    /**
     * 是否包邮
     */
    private boolean isFreeShipping;

    /**
     * 会员等级抵扣
     */
    private BigDecimal memberDiscountAmount;

    /**
     * 一级分销商/加盟商所得佣金
     */
    private BigDecimal agentProfit;

    /**
     * 手续费金额
     */
    private BigDecimal chargeAmount;

}
