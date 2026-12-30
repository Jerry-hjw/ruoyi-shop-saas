package com.ruoyi.shop.model;

import lombok.Data;

@Data
public class ShopActivityHistoryModel {

    private Long activityId;

    private Long activityProductId;

    private Long activitySkuId;

    private Long productId;

    private Long skuStockId;

    private Long warehouseId;

    private Integer count;

    private Integer surplusStock;

    private Integer productType;
}
