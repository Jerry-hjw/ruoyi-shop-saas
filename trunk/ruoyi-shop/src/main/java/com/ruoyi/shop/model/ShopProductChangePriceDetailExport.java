package com.ruoyi.shop.model;

import com.ruoyi.common.annotation.Excel;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * @description:
 * @author: genlin.Li
 * @create: 2023-10-11 14:58
 **/
@Data
public class ShopProductChangePriceDetailExport implements Serializable {

    @Excel(name = "商品编号")
    private Long productId;

    @Excel(name = "商品",width = 22)
    private String productName;

    private String spData;

    @Excel(name = "规格")
    private String skuName;

//    @Excel(name = "零售价（前）",scale=0)
    private BigDecimal originalPriceBefore;

    @Excel(name = "零售价",scale=0)
    private BigDecimal originalPrice;

    /**
     * 会员价格（前）
     */
//    @Excel(name = "会员价格（前）",scale=0)
    private BigDecimal priceBefore;


    /**
     * 会员价格（前）
     */
    @Excel(name = "会员价格",scale=0)
    private BigDecimal price;

    /**
     * 初级加盟价格（前）
     */
//    @Excel(name = "初级加盟价格（前）",scale=0)
    private BigDecimal agentPriceBefore;

    /**
     * 初级加盟价格
     */
    @Excel(name = "初级加盟价格",scale=0)
    private BigDecimal agentPrice;


    /**
     * 高级加盟价格（前）
     */
//    @Excel(name = "高级加盟价格（前）",scale=0)
    private BigDecimal secAgentPriceBefore;


    /**
     * 高级加盟价格
     */
    @Excel(name = "高级加盟价格",scale=0)
    private BigDecimal secAgentPrice;

    /**
     * 区域加盟价（前）
     */
//    @Excel(name = "区域加盟价（前）",scale=0)
    private BigDecimal regionalAgentPriceBefore;

    /**
     * 区域加盟价
     */
    @Excel(name = "区域加盟价",scale=0)
    private BigDecimal regionalAgentPrice;

    /**
     * 省级加盟价（前）
     */
//    @Excel(name = "省级加盟价（前）",scale=0)
    private BigDecimal provincialAgentPriceBefore;

    /**
     * 省级加盟价
     */
    @Excel(name = "省级加盟价",scale=0)
    private BigDecimal provincialAgentPrice;

    /**
     * 总分成利润
     */
//    @Excel(name = "总部利润价(前)",scale=0)
    private BigDecimal totalProfitPriceBefore;

    /**
     * 总分成利润
     */
    @Excel(name = "总部利润价",scale=0)
    private BigDecimal totalProfitPrice;


    /**
     * 总分成利润
     */
//    @Excel(name = "总部利润（前）",scale=0)
    private BigDecimal totalProfitBefore;

    /**
     * 总分成利润
     */
    @Excel(name = "总部利润",scale=0)
    private BigDecimal totalProfit;


    /**
     * 商品锚定币种
     */
    @Excel(name = "锚定币种")
    private String exchangeCurrency;

    /**
     * 调价前汇率
     */
    @Excel(name = "调价汇率（前）",scale=6)
    private BigDecimal exchangeRateBefore;

    /**
     * 调价后汇率
     */
    @Excel(name = "调价汇率（后）",scale=6)
    private BigDecimal exchangeRateAfter;

    @Excel(name = "汇率浮动比例")
    private String exchangeRateRatio;

}
