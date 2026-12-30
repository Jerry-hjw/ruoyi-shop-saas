package com.ruoyi.model;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
public class ShopOrderWarehouseProductsModel {

    private Long productId;

    private Long skuStockId;


    private Long id;

    private Long orderId;

    private Long warehouseProductsId;

    private Long orderItemId;

    private String rfid;

    /**
     * 是否为退货商品:0 否，1 是
     */
    private Integer isRefund;
}
