package com.ruoyi.shop.model;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class TakeDeliveryProductModel {

    private String productName;

    private String productSn;

    private Integer takeCount;

    private BigDecimal productAmount;

    private BigDecimal totalAmount;

    private Integer serialNumber;
}
