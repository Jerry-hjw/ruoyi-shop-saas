package com.ruoyi.shop.model;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 利润类
 *
 * @author Ben.
 */
@Data
public class Profit {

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
     * 分销商利润
     */
    private BigDecimal agentProfit;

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
     * 会员价&加盟商价
     */
    private TmpPrice tmpPrice;

    /**
     * 手续费金额
     */
    private BigDecimal chargeAmount;

}
