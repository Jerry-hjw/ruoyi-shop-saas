package com.ruoyi.model;

import com.ruoyi.model.domain.ErpStockOutDetail;
import com.ruoyi.model.domain.ErpStockOutDetailRfid;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class StockOutDetailModel extends ErpStockOutDetail {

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

    private List<ErpStockOutDetailRfid> rfidList;

}
