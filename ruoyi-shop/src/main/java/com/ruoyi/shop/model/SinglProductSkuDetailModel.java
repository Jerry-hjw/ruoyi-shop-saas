package com.ruoyi.shop.model;

import lombok.Data;

import java.math.BigDecimal;
@Data
public class SinglProductSkuDetailModel {

    /**
     *规格id
     */
    private Long id;

    /**
     * 商品图片
     */
    private String pic;

    /**
     * 商品售价
     */
    private BigDecimal price;

    /**
     * 进货价
     */
    private BigDecimal costPrice;

    /**
     * 库存
     */
    private Long stock;

    /**
     * 规格名称
     */
    private String spDataName;
    
    /**
     * SKU 编号
     */
    private String skuCode;


    //当前库存总数
    private Integer stockCountQty;

    //已采购数
    private Integer purchaseQty;

    //在途数
    private Integer toPurchaseQty;

    //移动平均价
    private BigDecimal unitCost;

    /**
     * 最低采购单价
     */
    private BigDecimal lowPurchaseUniPrice;

    /**
     * 最高采购单价
     */
    private BigDecimal highPurchaseUniPrice;

    /**
     * 期酒价
     */
    private BigDecimal enPrimeurPrice;


}
