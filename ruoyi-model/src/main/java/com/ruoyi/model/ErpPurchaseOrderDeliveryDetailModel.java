package com.ruoyi.model;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

@Data
public class ErpPurchaseOrderDeliveryDetailModel implements Serializable {

    private Long id;

    private Long purchaseOrderDeliveryId;

    private Long productId;

    private String productName;

    private Long productSkuId;

    private String spData;

    private Long unitId;

    private Integer packingQty;

    private Integer purchaseQuantity;

    private Integer completeQuantity;

    //采购单价
    private BigDecimal price;

    //已送货数量
    private Integer deliveryQuantity;

    //本次送货数量
    private Integer deliveryQty;

    //已进仓数(已审批）
    private Integer inStockQuantity;

    //已完成进仓数
    private Integer completeQty;

    //成本价
    private BigDecimal unitCost;

    //可进数量
    private Integer productCount;

}
