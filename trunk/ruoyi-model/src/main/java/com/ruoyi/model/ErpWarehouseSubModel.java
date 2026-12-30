package com.ruoyi.model;

import com.ruoyi.common.annotation.Excel;
import com.ruoyi.model.domain.ErpInventory;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.math.BigDecimal;

@Data
@ToString
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@Accessors(chain = true)
public class ErpWarehouseSubModel extends ErpInventory {

    @Excel(name = "子仓库ID", sort = 0)
    private Long warehouseSubId;

    @Excel(name = "仓库ID", sort = 0)
    private Long warehouseId;

    @Excel(name = "仓库", sort = 0)
    private String warehouseName;

    @Excel(name = "仓库", sort = 0)
    private String warehouseSubName;

    /**
     * 货号(shop_product.product_sn)
     */
    @Excel(name = "商品货号", sort = 153)
    private String productSn;

    @Excel(name = "商品编号", sort = 153)
    private Long Id;

    @Excel(name = "商品名称", sort = 40)
    private String productName;

    @Excel(name = "规格", sort = 50)
    private String productSku;

    @Excel(name = "上架状态", sort = 60, readConverterExp = "0=下架,1=上架")
    private Integer onSaleStatus;

    @Excel(name = "商品类型", sort = 60)
    private Integer productType;

    /**
     * 销售库存
     */
    @Excel(name = "销售库存", sort = 105)
    private Integer salesInventory;

    @Excel(name = "组装库存", sort = 100)
    private Integer constituteQuantity;

    @Excel(name = "总库存", sort = 100)
    private Integer totalQuantity;

    /**
     * 商品销售价 shop_product.price
     */
    @Excel(name = "会员价", sort = 120)
    private BigDecimal productPrice;

    /**
     * 一级分销价格 shop_product_detail.agent_price
     */
    @Excel(name = "初级加盟价", sort = 130)
    private BigDecimal agentPrice;

    /**
     * 商品销售价 shop_product.sec_agent_price
     */
    @Excel(name = "高级加盟价", sort = 140)
    private BigDecimal secAgentPrice;

    /**
     * 一级分销价格 shop_product_detail.agent_price
     */
    @Excel(name = "区域加盟价", sort = 130)
    private BigDecimal regionalAgentPrice;

    /**
     * 商品销售价 shop_product.sec_agent_price
     */
    @Excel(name = "省级加盟价", sort = 140)
    private BigDecimal provincialAgentPrice;

    @Excel(name = "单位", sort = 160)
    private String unitName;

    private String productSkuName;

    /**
     * yyyy-MM-dd HH:mm:ss
     */
    private String updateItmeStr;

    private Boolean all;

    /**
     * 成本价
     */
    @Excel(name = "单支成本价", sort = 119)
    private BigDecimal costPrice;

    /**
     * 单支成本价
     */
    @Excel(name = "单支成本价", sort = 119)
    private BigDecimal singleCostPrice;

    private Integer inventoryMin;

    private Integer inventoryMax;

    private Integer combineStock;

    private Integer costMin;

    private Integer costMax;

    private String years;

    private String origin;

    private Long productCategoryId;

}
