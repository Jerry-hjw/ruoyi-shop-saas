package com.ruoyi.shop.model;

import com.ruoyi.shop.domain.ShopProduct;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class ShopProductSearchModel extends ShopProduct {

    private Long bondSale;

    private Long domesticSale;

    private Long overseasSale;

    private BigDecimal bondPrice;

    private BigDecimal domesticPrice;

    private BigDecimal overseasPrice;

    private Integer bondStatus;

    private Integer domesticStatus;

    private Integer overseasStatus;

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
}
