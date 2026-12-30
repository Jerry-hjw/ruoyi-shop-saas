package com.ruoyi.shop.form;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class SupplierCompareForm {

    private Integer pageSize;

    private Integer currentPage;

    private Long productId;

    private Integer warehouseType;

    private String currency;

    private BigDecimal exchangeRate;

    private Long skuStockId;
}
