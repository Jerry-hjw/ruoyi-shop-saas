package com.ruoyi.model;

import lombok.Data;

@Data
public class ErpCountPurchaseDtlModel {

    private Long productId;

    private Long skuStockId;

    private Integer productType;

    private Long unitId;
    private Integer sumPurchaseQuantity;
    private Integer sumCompleteQuantity;
    private Integer sumDeliveryQuantity;

    public int getPurWithoutDeliQry() {
        return sumPurchaseQuantity - sumCompleteQuantity - sumDeliveryQuantity;
    }


}
