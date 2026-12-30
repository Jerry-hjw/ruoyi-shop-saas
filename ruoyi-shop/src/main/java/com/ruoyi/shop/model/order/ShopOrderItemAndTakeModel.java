package com.ruoyi.shop.model.order;

import lombok.Data;

import java.util.Date;

@Data
public class ShopOrderItemAndTakeModel {

    private Long orderItemId;

    private Long orderId;

    private String orderSn;

    private String memberPhone;

    private Long productId;

    private Long productSkuId;

    private Integer productType;

    private String productSn;

    private String productName;

    private Long warehouseId;

    private Integer takeCount;

    private Date createTime;

}
