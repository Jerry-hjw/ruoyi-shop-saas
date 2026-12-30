package com.ruoyi.shop.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.shop.domain.ShopChangeProductPriceDetail;
import com.ruoyi.shop.domain.ShopProductPricePercentage;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

@Data
public class ShopProductChangePriceModel extends ShopChangeProductPriceDetail {


    private String productSn;

    private String productUnit;

    private BigDecimal skuPrice;

    private BigDecimal skuOriginalPrice;

    private BigDecimal skuAgentPrice;

    private BigDecimal skuSecAgentPrice;

    private BigDecimal skuRegionalAgentPrice;

    private BigDecimal skuProvincialAgentPrice;

    private Integer isRemovable;

    /**
     * 市场价（前）
     */
    @Excel(name = "零售价（前）")
    private BigDecimal originalPriceBefore;

    /**
     * 会员价格（前）
     */
    @Excel(name = "会员价格（前）")
    private BigDecimal priceBefore;

    /**
     * 初级加盟价格（前）
     */
    @Excel(name = "初级加盟价格（前）")
    private BigDecimal agentPriceBefore;

    /**
     * 高级加盟价格（前）
     */
    @Excel(name = "高级加盟价格（前）")
    private BigDecimal secAgentPriceBefore;

    /**
     * 区域加盟价（前）
     */
    @Excel(name = "区域加盟价（前）")
    private BigDecimal regionalAgentPriceBefore;

    /**
     * 省级加盟价（前）
     */
    @Excel(name = "省级加盟价（前）")
    private BigDecimal provincialAgentPriceBefore;

    //分销方式
    private Integer promotionType;

    //分销金额
    private BigDecimal shareAmount;

    //分销比例
    private BigDecimal shareRatio;

    //分销有效期
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date endTime;


    /**
     * 改价百分比对象
     */
    private ShopProductPricePercentage percentage;

    /**
     * 最高采购价
     */
    private BigDecimal purchasePriceMax;

    /**
     * 最低采购价
     */
    private BigDecimal purchasePriceMin;

    /**
     * 最新采购价
     */
    private BigDecimal purchasePriceNew;






}
