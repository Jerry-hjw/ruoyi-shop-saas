package com.ruoyi.shop.model;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class SinglProductModel {

    /**
     * ID
     */
    private Long id;

    /**
     * 商品图片
     */
    private String pic;

    /**
     * 商品名称
     */
    private String name;

    /**
     * 商品单位
     */
    private String unit;

    /**
     * 采购价
     */
    private BigDecimal costPrice;

    /** 商品货号 */
    private String productSn;

    private BigDecimal price;

    private BigDecimal bondPrice;

    private BigDecimal domesticPrice;

    private BigDecimal overseasPrice;

    private BigDecimal bondAgentPrice;

    private BigDecimal bondSecAgentPrice;

    private BigDecimal bondRegionalAgentPrice;

    private BigDecimal bondProvincialAgentPrice;

    private BigDecimal domesticAgentPrice;

    private BigDecimal domesticSecAgentPrice;

    private BigDecimal domesticRegionalAgentPrice;

    private BigDecimal domesticProvincialAgentPrice;

    private BigDecimal overseasAgentPrice;

    private BigDecimal overseasSecAgentPrice;

    private BigDecimal overseasRegionalAgentPrice;

    private BigDecimal overseasProvincialAgentPrice;

    private BigDecimal enPrimeurPrice;


    /** 是否参与汇率浮动自动调价(0:不参与；1：参与) */
    private Integer exchangeAutoPrice;

    /** 自动调价目标币种 */
    private String exchangeCurrency;

    //汇率最低浮动比
    private BigDecimal exchangeFloatingRatio;
    //汇率最低浮动比
    private BigDecimal exchangeMaxFloatingRatio;

    //最低利润
    private BigDecimal exchangeMinProfit;

    //汇率
    private BigDecimal lastExchangeRate;
}
