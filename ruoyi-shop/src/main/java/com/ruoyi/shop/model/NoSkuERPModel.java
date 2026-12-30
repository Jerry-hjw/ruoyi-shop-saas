package com.ruoyi.shop.model;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class NoSkuERPModel {

    private Long productId;

    private Integer warehouseType;

    private BigDecimal originalPrice;

    private BigDecimal price;

    private BigDecimal agentPrice;

    private BigDecimal secAgentPrice;

    /** 区域加盟价格 */
    private BigDecimal regionalAgentPrice;

    /** 省级加盟价格 */
    private BigDecimal provincialAgentPrice;

    private Long stock;

    private Long lowStock;

    private Integer status;

    private BigDecimal priceOld;

    private BigDecimal agentPriceOld;

    private BigDecimal secAgentPriceOld;

    /** 区域加盟价格 */
    private BigDecimal regionalAgentPriceOld;

    /** 省级加盟价格 */
    private BigDecimal provincialAgentPriceOld;

}
