package com.ruoyi.model;

import lombok.Data;
import lombok.ToString;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * @program: ErpStockInController.java
 * @description: 臨時
 * @author: genlin.Li
 * @create: 2023-02-08 10:05
 **/
@Data
@ToString
public class TempModel implements Serializable {

    private Long productId;

    private Long skuStockId;

    private BigDecimal beforePrice;

    private BigDecimal price;
}
