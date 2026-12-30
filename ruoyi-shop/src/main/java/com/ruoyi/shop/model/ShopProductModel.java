package com.ruoyi.shop.model;

import com.ruoyi.shop.domain.ShopPrefrenceAreaProductRelation;
import com.ruoyi.shop.domain.ShopProductAttributeValue;
import com.ruoyi.shop.domain.ShopProductLadder;
import com.ruoyi.shop.domain.ShopSubjectProductRelation;
import com.ruoyi.shop.domain.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * 创建和修改商品时使用的参数
 * Created by macro on 2018/4/26.
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class ShopProductModel extends ShopProduct {

    private List<ShopProductLadder> productLadderList;

    private List<ShopProductFullReduction> productFullReductionList;

    private List<ShopMemberPrice> memberPriceList;

    private List<ShopSkuStock> skuStockList;

    /**
     * 保税仓SKU规格
     */
    private List<ShopSkuStock> skuStockBondedList;
    /**
     * 国内仓SKU规格
     */
    private List<ShopSkuStock> skuStockDomesticList;
    /**
     * 海外仓SKU规格
     */
    private List<ShopSkuStock> skuStockOverseasList;

    private List<ShopProductAttributeValue> productAttributeValueList;
    /**
     * 保税仓参数信息
     */
    private List<ShopProductAttributeValue> productAttributeValueBondedList;
    /**
     * 国内仓参数信息
     */
    private List<ShopProductAttributeValue> productAttributeValueDomesticList;
    /**
     * 海外场参数信息
     */
    private List<ShopProductAttributeValue> productAttributeValueOverseasList;

    private List<ShopSubjectProductRelation> subjectProductRelationList;

    private List<ShopPrefrenceAreaProductRelation> prefrenceAreaProductRelationList;

    private List<CombinProductModel> combinProductList;

    private List<CombinToCombin> combinToCombinList;
    /**
     * 保税仓仓库信息
     */
    private ShopBondedWarehouse bondedWarehouse;
    /**
     * 国内仓仓库信息
     */
    private ShopDomesticWarehouse domesticWarehouse;
    /**
     * 海外仓仓库信息
     */
    private ShopOverseasWarehouse overseasWarehouse;

    private String warehouseTypes;

    List<ShopProduct> selectAssociateProductList;

    private String spData;

    private String specName;

}
