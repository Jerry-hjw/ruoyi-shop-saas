package com.ruoyi.model;

import com.ruoyi.model.domain.ErpStockOutDetailRfid;
import lombok.Data;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@Data
public class ErpB2bPurchaseOrderDetailModel {

    //商品信息
    private Long purchaseId;
    private String productSn;
    private String spData;
    private String productName;
    private String brandName;
    private String subTitle;
    private Integer isRemovable;
    private Integer isCollection;
    private String productRfid;
    private Integer specType;
    private String unitName;
    private String productAttributeCategory;
    private String productCategory;
    private String capacity;
    private String year;
    private String codeOriginWineryUuid;
    private String codeOriginWineryCode;
    private String codeOriginWineryName;
    private Integer packingQty;
    private Integer singleQuantity;

    private List<ErpStockOutDetailRfid> rfidList;

    //复合商品的单品信息
    private InnerSaleProductModel productCombin;

    //采购信息
    private Integer quantity;
    private BigDecimal price;

    //查询回填
    private Long productId;
    private Long unitId;
    private Long productSkuId;


    private Long id;
    private BigDecimal sumPrice;
    private BigDecimal tariffAmount;
    private BigDecimal sumTariffAmount;
    private BigDecimal transactionAmount;
    private BigDecimal sumTransactionAmount;
    private BigDecimal incidentalAmount; //
    private BigDecimal incidentalAmountSum;//；incidentalAmount * packingQTY * quantity
    private BigDecimal sumIncidentalAmount; //incidentalAmountSum * quantity
    private BigDecimal costPrice; //sumSingleTariff + sumSingleIncidental + item.sumTransactionAmount

    //关联erp_b2b_purchase_order表信息
    private BigDecimal exchangeRate;
    private String currency;
    private Integer supplierId;
    private Date createTime;

    private BigDecimal singlePrice;
    private BigDecimal boxPrice;
}
