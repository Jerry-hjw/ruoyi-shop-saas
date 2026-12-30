package com.ruoyi.shop.model;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class ShopLogPriceModel {

    private Long userId;

    private String userName;

    private BigDecimal price;

    private BigDecimal oldPrice;

    private BigDecimal memberPrice;

    private Integer activityType;

    private Long productId;

    private Long skuId;

    private Long activityId;

    private Integer warehouseType;

    private Integer franchiseeType;


    public ShopLogPriceModel(Long userId, String userName, BigDecimal price, BigDecimal oldPrice, BigDecimal memberPrice, Integer activityType, Long productId, Long skuId, Long activityId, Integer warehouseType, Integer franchiseeType) {
        this.userId = userId;
        this.userName = userName;
        this.price = price;
        this.oldPrice = oldPrice;
        this.memberPrice = memberPrice;
        this.activityType = activityType;
        this.productId = productId;
        this.skuId = skuId;
        this.activityId = activityId;
        this.warehouseType = warehouseType;
        this.franchiseeType = franchiseeType;
    }
}
