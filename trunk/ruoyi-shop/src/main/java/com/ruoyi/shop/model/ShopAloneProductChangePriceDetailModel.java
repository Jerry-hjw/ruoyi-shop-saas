package com.ruoyi.shop.model;

import com.baomidou.mybatisplus.annotation.TableField;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.annotation.Excel;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * @author ligenlin
 * @create 2022-05:19-16:33
 */
@Data
public class ShopAloneProductChangePriceDetailModel implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    private Integer status;

    private Integer warehouseType;

    private Long skuStockId;

    private String title;

    private String remark;

    private BigDecimal originalPricePercentage;

    private BigDecimal pricePercentage;


    private BigDecimal agentPricePercentage;


    private BigDecimal secAgentPricePercentage;

    private BigDecimal regionalAgentPricePercentage;

    private BigDecimal provincialAgentPricePercentage;

    /**
     * 改价单id
     */
    @Excel(name = "改价单id")
    private Long changeProductPriceId;

    /**
     * 商品id
     */
    @Excel(name = "商品id")
    private Long productId;

    private BigDecimal originalPrice;

    private BigDecimal price;

    private BigDecimal agentPrice;

    private BigDecimal secAgentPrice;

    /** 区域加盟价格 */
    private BigDecimal regionalAgentPrice;

    /** 省级加盟价格 */
    private BigDecimal provincialAgentPrice;


    /**
     * 市场价（前）
     */
    @Excel(name = "零售价（前）")
    private BigDecimal originalPriceBefore;

    /**
     * 市场价（后）
     */
    @Excel(name = "零售价（后）")
    private BigDecimal originalPriceAfter;

    /**
     * 会员价（前）
     */
    @Excel(name = "会员价（前）")
    private BigDecimal priceBefore;

    /**
     * 会员价（后）
     */
    @Excel(name = "会员价（后）")
    private BigDecimal priceAfter;

    /**
     * 初级加盟价（前）
     */
    @Excel(name = "初级加盟价（前）")
    private BigDecimal agentPriceBefore;

    /**
     * 初级加盟价（后）
     */
    @Excel(name = "初级加盟价（后）")
    private BigDecimal agentPriceAfter;

    /**
     * 高级加盟价（前）
     */
    @Excel(name = "高级加盟价（前）")
    private BigDecimal secAgentPriceBefore;

    /**
     * 高级加盟价（后）
     */
    @Excel(name = "高级加盟价（后）")
    private BigDecimal secAgentPriceAfter;

    /**
     * 区域加盟价（前）
     */
    @Excel(name = "区域加盟价（前）")
    private BigDecimal regionalAgentPriceBefore;

    /**
     * 区域加盟价（后）
     */
    @Excel(name = "区域加盟价（后）")
    private BigDecimal regionalAgentPriceAfter;

    /**
     * 省级加盟价（前）
     */
    @Excel(name = "省级加盟价（前）")
    private BigDecimal provincialAgentPriceBefore;

    /**
     * 省级加盟价（后）
     */
    @Excel(name = "省级加盟价（后）")
    private BigDecimal provincialAgentPriceAfter;

    @Excel(name = "总部利润价(前)")
    private BigDecimal totalProfitPriceBefore;

    @Excel(name = "总部利润价(后)")
    private BigDecimal totalProfitPrice;

    @Excel(name = "总部利润（前）")
    private BigDecimal totalProfitBefore;

    @Excel(name = "总部利润（后）")
    private BigDecimal totalProfit;



    @Excel(name = "成本价")
    private BigDecimal unitCost;

    @Excel(name = "最高进货价")
    private BigDecimal inPrice;


    /**
     * 审核时间
     */
    @Excel(name = "审核时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date approveTime;

    /**
     * 创建时间
     */
    @Excel(name = "创建时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;





    private String productName;

    private String spData;

    private String skuName;


    //库存
    private Long stock;

    //最新进货价
    private BigDecimal newPrice;

    /**
     * 商品锚定币种
     */
    @Excel(name = "锚定币种")
    private String exchangeCurrency;
    /**
     * 调价前汇率
     */
    @Excel(name = "调价汇率（前）")
    private BigDecimal exchangeRateBefore;

    /**
     * 调价后汇率
     */
    @Excel(name = "调价汇率（后）")
    private BigDecimal exchangeRateAfter;

    /**
     * 汇率浮动比例
     */
    @Excel(name = "汇率浮动比例")
    private String exchangeRateRatio;
}
