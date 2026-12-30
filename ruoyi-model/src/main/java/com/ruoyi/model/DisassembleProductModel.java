package com.ruoyi.model;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class DisassembleProductModel {
    private Long productId;

    private String productName;

    private Long productSkuId;

    private String skuName;

    private Long unitId;

    private String unitName;

    private Integer quantity;

    private BigDecimal price;

}
