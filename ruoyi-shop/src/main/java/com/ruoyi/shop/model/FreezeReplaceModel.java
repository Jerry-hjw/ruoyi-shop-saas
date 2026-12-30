package com.ruoyi.shop.model;

import lombok.Data;

@Data
public class FreezeReplaceModel {
    private Integer stockQuantity;
    private Integer lockQuantity;
    private Long productId;
    private Long unitId;
    private Integer productType;
    private Long skuStockId;
    private Long subWarehouseId;
}
