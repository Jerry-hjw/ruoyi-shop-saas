package com.ruoyi.model.api.v1.response.body.foreign;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class ForeignStockOutDetailModel {

    private String productName;

    private String spData;

    private String unitName;

    private Integer stockQty;

    private Integer lockQty;

    private String productSn;

    private String productCategory;

    private String productAttributeCategory;

    private BigDecimal price;

    private BigDecimal inStockPrice;

    private Integer isRemovable;

    private Integer outedQty;

    private Integer toOutQty;

    //提货数量
    private Integer takeCount;

    private List<ForeignErpStockOutDetailRfid> rfidList;
}
