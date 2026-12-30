package com.ruoyi.shop.model;

import lombok.Data;

import java.math.BigDecimal;

/**
 * @description:自动改价定时任务model
 * @author: genlin.Li
 * @create: 2023-09-11 13:59
 **/
@Data
public class ShopChangeExchangeTaskModel {


    private Integer specType;


    /**
     * 商品类型0--单品 1-- 套装 2 --复合
     */
    private Integer productType;

    /**
     * 商品id
     */
    private Long productId;

    /**
     * 规格id
     */
    private Long skuStockId;

    /**
     * 会员价格
     */
    private BigDecimal price;

    /**
     * 初级加盟价格
     */
    private BigDecimal agentPrice;

    /**
     * 高级加盟价格
     */
    private BigDecimal secAgentPrice;

    /**
     * 区域加盟价
     */
    private BigDecimal regionalAgentPrice;

    /**
     * 省级加盟价
     */
    private BigDecimal provincialAgentPrice;

    /**
     * 市场价
     */
    private BigDecimal originalPrice;

    /**
     * 成本价（平均）
     */
    private BigDecimal unitCost;

    /**
     * 进货价（最高）
     */
    private BigDecimal inPrice;

    /**
     * 总部利润价
     */
    private BigDecimal totalProfitPrice;

    /**
     * 总部利润
     */
    private BigDecimal totalProfit;

    /**
     * 库存
     */
    private Integer stock;

    /**
     * 最新进货价
     */
    private BigDecimal newPrice;

    /**
     * 组装数量
     */
    private Integer combinQty;

    /**
     * 组装商品
     */
    private Long relateProductId;

    /**
     * 组装单品规格id
     */
    private Long relateSkuStockId;

    /** 自动调价目标币种 */
    private String exchangeCurrency;

    //汇率最低浮动比
    private BigDecimal exchangeFloatingRatio;
    //汇率最低浮动比
    private BigDecimal exchangeMaxFloatingRatio;

    //最低利润
    private BigDecimal exchangeMinProfit;

    //旧汇率
    private BigDecimal lastExchangeRate;

    //新汇率
    private BigDecimal newExchangeRate;

}
