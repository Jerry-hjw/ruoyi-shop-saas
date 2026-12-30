package com.ruoyi.model;

import lombok.Data;
import lombok.ToString;

//组装详细model
@ToString
@Data
public class ProductCombinDatailModel {

    private Long id;

    private Integer type;//1拆装，2组装

    private Long productId;//商品id

    private String productName;//商品名称

    private Long skuId;//规格id

    private String skuName;//规格名称

    private Long erpUnitId;//商品单位id

    private String unitName;//商品单位名称

    private Long unitQty;//组合数量

    private Long stockQty;//库存数量

    private Integer difference;//数量差额

    private Double unitCost;//单位成本

    private Double totalCos;//总成本

    private Integer totalQuantity;

}
