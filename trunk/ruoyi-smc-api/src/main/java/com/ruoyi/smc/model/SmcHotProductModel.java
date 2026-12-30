package com.ruoyi.smc.model;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class SmcHotProductModel {
    private Long id;

    private Long productId;

    private String pic;

    private String name;

    private String subTitle;

    private BigDecimal price;

    private BigDecimal originalPrice;

    private Integer warehouseType;

    private BigDecimal agentPrice;

    private BigDecimal secAgentPrice;

    private BigDecimal regionalAgentPrice;

    private BigDecimal provincialAgentPrice;

    private Long stockQuantity;

    private Integer isCollection;

    private Integer sale;

    private String unit;

    private Integer combinStock;

    //计算出来的佣金
    private BigDecimal commission;
}
