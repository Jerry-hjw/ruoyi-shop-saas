package com.ruoyi.model;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 总库存商品信息
 */
@Data
public class InventoryWarehouseTypeProductModel {

    private Long id;

    private Integer warehouseType;

    private Long productId;

    private Long skuStockId;

    private BigDecimal stockQty;

    private BigDecimal unitCost;

    private String productName;

    private String spData;

    private String pic;

    private Integer pageNum;//页码

    private Integer pageSize;//每页记录数量
}
