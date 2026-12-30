package com.ruoyi.shop.model;

import lombok.Data;
import lombok.ToString;

import java.io.Serializable;
import java.math.BigDecimal;

@Data
@ToString
public class ShopProductChangePriceCompositeModel implements Serializable {

    private static final long serialVersionUID = 1L;

    private Integer productNum;

    private Long compositeProductId;

    private BigDecimal unitCost;

    private BigDecimal inPrice;

    private String productName;


    // "组合商品所需数量(库存)")
    private Integer productCombinStock;

    //库存
    private Integer stock;

    private Integer type;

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
     * 市场价（前）
     */
    private BigDecimal originalPriceBefore;

    /**
     * 会员价格（前）
     */
    private BigDecimal priceBefore;

    /**
     * 初级加盟价格（前）
     */
    private BigDecimal agentPriceBefore;

    /**
     * 高级加盟价格（前）
     */
    private BigDecimal secAgentPriceBefore;

    /**
     * 区域加盟价（前）
     */
    private BigDecimal regionalAgentPriceBefore;

    /**
     * 省级加盟价（前）
     */
    private BigDecimal provincialAgentPriceBefore;

    /**
     * 总分成利润
     */
    private BigDecimal totalProfitPrice;

    /**
     * 总分成利润
     */
    private BigDecimal totalProfitPriceBefore;

    /**
     * 总分成利润
     */
    private BigDecimal totalProfit;


    /**
     * 总分成利润
     */
    private BigDecimal totalProfitBefore;

   private Integer isRemovable;

    //最新进货价
    private BigDecimal newPrice;

    //商品类型0--单品 1-- 套装 2 --复合
    private Integer productType;

    //组装数量
    private Integer combinQty;
    //组装单品商品id
    private Long relateProductId;

    //组装单品规格id
    private Long relateSkuStockId;

    /**
     * 商品锚定币种
     */
    private String exchangeCurrency;

    /**
     * 调价前汇率
     */
    private BigDecimal exchangeRateBefore;

    /**
     * 调价后汇率
     */
    private BigDecimal exchangeRateAfter;

}
