package com.ruoyi.model;

import lombok.Data;

@Data
public class StockAdjustDetailModel {
    private Long productId;
    private String productName;
    private Long skuStockId;
    private String productSku;
    private Integer stockQuantity;
    private Integer lockQuantity;
    private Integer constituteQuantity;
    private Integer adjustQty;
    private Integer lockAdjustNumber;
    private Integer constituteAdjustNumber;
    private Long unitId;
    private String unitName;
    private String warehouseId;
    private String warehouseName;

    private String warehouseSubId;
    private String warehouseSubName;

    private Long adjustDetailId;
    private String spData;
    private String logo;
    private String productPic;
    private String skuStockPic;

}
