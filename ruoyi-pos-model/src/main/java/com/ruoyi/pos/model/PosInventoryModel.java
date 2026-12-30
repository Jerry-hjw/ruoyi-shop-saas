package com.ruoyi.pos.model;

import java.math.BigDecimal;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author zhengyu
 */
@Data
public class PosInventoryModel {

    /**
     * 商品类型 0：单品 1：套装
     */
    @ApiModelProperty(value = "商品类型 0：单品 1：套装", example = "1")
    private Integer productType;

    @ApiModelProperty(value = "库存记录ID", example = "1")
    private Long id;

    @ApiModelProperty(value = "仓库编号", example = "1")
    private Long warehouseId;

    @ApiModelProperty(value = "子仓库编号", example = "1")
    private Long warehouseSubId;

    @ApiModelProperty(value = "商品编号", example = "1")
    private Long productId;

    @ApiModelProperty(value = "规格ID", example = "1")
    private Long skuStockId;

    @ApiModelProperty(value = "库存数量（可用）", example = "1")
    private Integer stockQuantity;

    @ApiModelProperty(value = "销售库存", example = "1")
    private Integer saleQuantity;

    @ApiModelProperty(value = "库存数量（冻结）", example = "1")
    private Integer lockQuantity;

    @ApiModelProperty(value = "库存数量（组装）", example = "1")
    private Integer constituteQuantity;

//    @ApiModelProperty(value = "上次盘点数（可用）", example = "1")
//    private Integer lastCheckQuantity;
//
//    @ApiModelProperty(value = "上次盘点数（冻结）", example = "1")
//    private Integer lastCheckLockQuantity;
//
//    @ApiModelProperty(value = "上次盘点数（组装）", example = "1")
//    private Integer lastCheckConstituteQuantity;

//    @ApiModelProperty(value = "单位ID", example = "1")
//    private Long unitId;

//    @ApiModelProperty(value = "成本价", example = "1")
//    private BigDecimal unitCost;

//    /** 商品类型 0：单品 1：套装 */
//    private Integer productType;

//    @ApiModelProperty(value = "仓库名称", example = "海外仓")
//    private String warehouseName;

//    @ApiModelProperty(value = "商品名称", example = "茅台飞天 ")
//    private String productName;

//    @ApiModelProperty(value = "规格描述", example = "容量：800ml")
//	private String productSkuName;

    @ApiModelProperty(value = "规格描述", example = "容量：800ml")
    private String productSku;

//    @ApiModelProperty(value = "单位名称", example = "瓶")
//    private String unitName;

    /**
     * 货号(shop_product.product_sn)
     */
//    @ApiModelProperty(value = "商品货号", example = "WFRMAGA0187E")
//    private String productSn;

//    @ApiModelProperty(value = "会员价", example = "260")
//    private BigDecimal productPrice;

    /**
     * 一级分销价格 shop_product_detail.agent_price
     */
//    @ApiModelProperty(value = "一级分销价格", example = "260")
//    private BigDecimal agentPrice;

    /**
     * 商品销售价 shop_product.sec_agent_price
     */
//    @ApiModelProperty(value = "二级分销价格", example = "260")
//    private BigDecimal secAgentPrice;

}
