package com.ruoyi.model;

import lombok.Data;

@Data
public class SubInventorModel {

    private Long warehouseId;

    private Long warehouseSubId;

    private Long productId;

    private Long skuStockId;

    private Long qty;

    private Long unitId;
    private Integer productType;


    public SubInventorModel() {
    }

    public SubInventorModel(Long warehouseId, Long warehouseSubId, Long productId, Long skuStockId, Long qty, Long unitId, Integer productType) {
        this.warehouseId = warehouseId;
        this.warehouseSubId = warehouseSubId;
        this.productId = productId;
        this.skuStockId = skuStockId;
        this.qty = qty;
        this.unitId = unitId;
        this.productType = productType;
    }
}
