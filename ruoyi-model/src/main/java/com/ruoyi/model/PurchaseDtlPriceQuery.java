package com.ruoyi.model;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class PurchaseDtlPriceQuery {
    private BigDecimal maxPrice;
    private BigDecimal minPrice;
    private BigDecimal LastPrice;
}
