package com.ruoyi.shop.model;

import lombok.Data;

import java.util.List;

//采购单信息商品详情
@Data
public class PurchaseOrderProductInfoModel {
    /**
     *
     */
    private Long id;

    /**
     * 商品名称
     */
    private String name;

    /** 货号 */
    private String productSn;

    //规格、
    private String skuStockId;

    /** 单位 */
    private String unit;

    //包装数量
    private Integer packingQty;

    //商品类型 0-- 单品 1--套装
    private Integer productType;

    //商品类型 0-- 单品 1--复合商品
    private Integer productIsRemovable;


    /**
     * 规格详情列表
     */
    private List<SinglProductSkuDetailModel> singlProductSkuDetailModels;

    /**
     * 规格类型
     */
    private Integer specType;

   // private BigDecimal costPrice;

    /**
     * 是否需要重新生成商品编码 （0：不是，1：是）
     */
    private Integer isRegenerateCode;
}
