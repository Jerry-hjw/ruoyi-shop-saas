package com.ruoyi.shop.model;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class PosProductInfoModel {

    private Long productId;
    private Long skuId;
    private Long brandId;
    private Long categoryId;
    private BigDecimal price;
    private Integer qty;
}
