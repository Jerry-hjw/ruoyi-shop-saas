package com.ruoyi.shop.model;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class OrderStaticModel {

    private String date;

    private Integer orderCount;

    private BigDecimal orderAmount;
}
