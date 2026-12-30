package com.ruoyi.shop.model;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

@Data
public class PurchaseOrderProductDetailModel implements Serializable {

    /***
     * 商品Id
     */
    private Long id;

    //采购单id
    private Long purchaseOrderId;
    /**
     * 商品名称
     */
    private String name;

    /** 货号 */
    private String productSn;

    private Integer warehouseType;

    //商品类型 0-- 单品 1--复合商品
    private Integer productIsRemovable;

    /**
     * 规格类型
     */
    private Integer specType;

    /** 单位 */
    private String unit;

    //包装数量
    private Integer packingQty;

    /**
     *规格id
     */
    private Long productSkuId;

    /**
     * 规格名称
     */
    private String spData;

    /**
     * 规格名称
     */
    private String spDataName;

    //当前库存总数
    private Integer stockCountQty;

    //已采购数
    private Integer purchaseQty;

    //在途数
    private Integer toPurchaseQty;

    //已发货数
    private Integer deliveryQty;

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
     * 是否可拆装：0：否；1：是(复合商品)
     * */
    private Integer isRemovable;


    //已送货数(采购单）
    private Integer deliveryQuantity;

    //已进仓数（采购单）
    private Integer completeQuantity;

    //期酒价
    private BigDecimal enPrimeurPrice;

    //采购单类型  0：采购单  1：内部采购单
    private Integer purchaseType;
}
