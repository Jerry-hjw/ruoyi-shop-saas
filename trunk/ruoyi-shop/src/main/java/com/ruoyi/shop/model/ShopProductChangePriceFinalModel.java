package com.ruoyi.shop.model;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class ShopProductChangePriceFinalModel {

    private Long productId;

    private Integer warehouseType;

    private String productSn;

    private String productName;

    private String productUnit;

    private Long skuStockId;

    private String skuName;

    private BigDecimal price;

    private BigDecimal originalPrice;

    private BigDecimal agentPrice;

    private BigDecimal secAgentPrice;

    private BigDecimal regionalAgentPrice;

    private BigDecimal provincialAgentPrice;

    private BigDecimal originalPriceBefore;

    private BigDecimal priceBefore;

    private BigDecimal agentPriceBefore;

    private BigDecimal secAgentPriceBefore;

    private BigDecimal regionalAgentPriceBefore;

    private BigDecimal provincialAgentPriceBefore;

    private BigDecimal totalProfit;

    private BigDecimal totalProfitPrice;

    private BigDecimal totalProfitPriceBefore;

    private BigDecimal totalProfitBefore;

    private BigDecimal unitCost;

    private BigDecimal inPrice;

    private BigDecimal newPrice;

    private Integer stock;

    private Integer isRemovable;

    //商品类型0--单品 1-- 套装 2 --复合
    private Integer productType;

    //组装数量
    private Integer combinQty;
    //组装单品商品id
    private Long relateProductId;

    //组装单品规格id
    private Long relateSkuStockId;

   /* //原分销价
    private BigDecimal distributionPrice;


    //原分销有效期
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date oldEndTime;*/

    private DistributorPromotionModel distributorPromotion;

    List<ShopProductChangePriceCompositeModel> compositeModelList;

}
