package com.ruoyi.model;

import lombok.Data;

@Data
public class ShopOrderDeliveryItemModel {

    private Long id;

    private Long orderId;

    private String orderSn;

    private Long deliveryId;

    private Long productId;

    private Long productSkuId;

    private Integer productQuantity;

    private Integer toOutQty;

    private Integer outQty;


}
