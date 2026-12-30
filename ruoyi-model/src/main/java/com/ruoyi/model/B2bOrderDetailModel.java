package com.ruoyi.model;

import com.ruoyi.common.annotation.Excel;
import com.ruoyi.model.domain.ErpStockOutDetailRfid;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class B2bOrderDetailModel {

    private Long id;
    /**
     * 商品id
     */
    @Excel(name = "商品id")
    private Long productId;

    private Long b2bOrderId;

    @Excel(name = "商品编码")
    private String productCode;

    /**
     * 商品信息
     */
    private String productSn;
    private String productName;
    private String unitName;
    private Integer isRemovable;
    private Integer specType;
    private Integer isCollection;
    private String brandName;
    private String productCategory;
    private String productAttributeCategory;
    private String productRfid;
    //复合商品的单品信息
    private InnerSaleProductModel productCombin;
    private String capacity;
    private String year;
    private String subTitle;
    private Long productAttributeCategoryId;
    private String codeOriginWineryUuid;
    private String codeOriginWineryCode;
    private String codeOriginWineryName;
    private Integer packingQty;
    /**
     * 规格
     */
    private String productSku;

    /**
     * 规格id
     */
    @Excel(name = "规格id")
    private Long skuStockId;

    /**
     * 规格
     */
    private String spData;

    /**
     * 计量单位id
     */
    @Excel(name = "计量单位id")
    private Long unitId;

    /**
     * 成本价
     */
    @Excel(name = "成本价")
    private BigDecimal costPrice;

    /**
     * 内部销售价
     */
    @Excel(name = "内部销售价")
    private BigDecimal price;

    /**
     * 入仓成本价
     */
    @Excel(name = "入仓成本价")
    private BigDecimal inStockCost;

    /**
     * 数量
     */
    @Excel(name = "数量")
    private Integer quantity;

    /**
     * 数量
     */
    @Excel(name = "数量")
    private BigDecimal totalAmount;

    private Integer stockQuantity;

    private Integer lockQuantity;

    private List<ErpStockOutDetailRfid> rfidList;

}
