package com.ruoyi.shop.model;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class OfflineSalesProductModel {

    private String productName;

    private String productSn;

    private Long productQuantity;

    private BigDecimal productAmount;

    private BigDecimal totalAmount;

    private BigDecimal discountAmount;

    private Integer serialNumber;
}
