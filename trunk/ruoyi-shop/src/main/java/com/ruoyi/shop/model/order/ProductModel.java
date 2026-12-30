package com.ruoyi.shop.model.order;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class ProductModel {

    private Long cartItemId;

    private Long productId;

    private Long productWarehouseId;

    private Long skuId;

    private Integer warehouseType;

    private String productName;

    private BigDecimal price;

    private Long quantity;

    private String productPic;

    private String spData;

    private Long stock;

    private boolean isUseCoupon;

}
