package com.ruoyi.shop.model;

import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @author ligenlin
 * @create 2022-06:10-16:00
 */
@Data
public class ShopProductPricePercentageModel {

    private Long id;

    //五等分零售价百分比
    private BigDecimal otherOriginalPricePercentage;

    //零售价百分比
    private BigDecimal originalPricePercentage;

    //会员价百分比
    private BigDecimal pricePercentage;

    //初级加盟价百分比
    private BigDecimal agentPricePercentage;

    //高级加盟价百分比
    private BigDecimal secAgentPricePercentage;
    //区域加盟价百分比
    private BigDecimal regionalAgentPricePercentage;
    //省级加盟价百分比
    private BigDecimal provincialAgentPricePercentage;
    //创建时间
    private Date createTime;
    //汇率最低浮动比例
    private BigDecimal exchangeFloatingRatio;
    //汇率最高浮动比例
    private BigDecimal exchangeMaxFloatingRatio;

    //最低利润
    private BigDecimal exchangeMinProfit;
}
