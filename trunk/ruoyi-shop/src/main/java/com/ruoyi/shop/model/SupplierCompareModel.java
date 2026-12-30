package com.ruoyi.shop.model;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class SupplierCompareModel {

    private Long productId;

    private String spData;

    //移动平均价
    private BigDecimal unitCost;

    /**
     * 最低采购单价
     */
    private BigDecimal minPrice;

    /**
     * 最高采购单价
     */
    private BigDecimal maxPrice;

    //期酒价
    private BigDecimal enPrimeurPrice;

    private Integer stockCountQty;

    private Integer purchaseQty;

    private Integer deliveryQty;

    private List<QuotationModel> quotationList;


}
