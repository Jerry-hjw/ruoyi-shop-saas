package com.ruoyi.shop.model;

import lombok.Data;

@Data
public class ErpWarehouseStock {

    private Long id;

    private String name;

    private Integer stockQuantity;

    private Integer count;

    private Long skuStockId;

    private Long productId;

}
