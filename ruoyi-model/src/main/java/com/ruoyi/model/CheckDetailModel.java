package com.ruoyi.model;

import com.ruoyi.common.annotation.Excel;
import com.ruoyi.model.domain.ErpStockCheckDetail;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 盘点详情记录
 */
@Data
public class CheckDetailModel extends ErpStockCheckDetail {

    private Long warehouseId;

    private String warehouseName;

    private Long warehouseSubId;

    private String warehouseSubName;

    @Excel(name = "商品名称", sort = 1, width = 80)
    private String productName;

    @Excel(name = "规格", sort = 2, width = 40)
    private String skuStockName;

    @Excel(name = "单位", sort = 3)
    private String unitName;

    /**
     * 库存总数
     */
    private Integer stockCount;

    /**
     * 库存总额
     */
    private BigDecimal sumPrice;

}
