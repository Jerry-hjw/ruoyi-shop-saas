package com.ruoyi.model;

import com.ruoyi.common.annotation.Excel;
import com.ruoyi.model.domain.ErpInventoryHistory;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.math.BigDecimal;

@Data
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
public class ErpInventoryHistoryModel extends ErpInventoryHistory implements Serializable {

    private static final long serialVersionUID = 1L;

    @Excel(name = "仓库", sort = 10)
    private String warehouseName;

    @Excel(name = "商品类型", sort = 65, readConverterExp = "0=单品,1=套装")
    private Integer productType;

    @Excel(name = "商品名称", sort = 20)
    private String productName;

    @Excel(name = "单位", sort = 66)
    private String unitName;

    private String productSkuName;

    @Excel(name = "规格", sort = 25)
    private String productSku;

    private String createTimeBegin;

    private String createTimeEnd;
    /**
     * 入仓采购单
     */
    private BigDecimal inPrice;

    //@Excel(name = "变动数量", sort = 40)
    private String changeQuantityStr;

    /**
     * 冻结变动数量
     */
    //@Excel(name = "变动数量（冻结）", sort = 55)
    private String lockChangeQuantityStr;

    /**
     * 单位价格
     */
    @Excel(name = "成本价", sort = 30)
    private BigDecimal unitCost;

    /**
     * 单支成本价
     */
    @Excel(name = "单支成本价", sort = 31)
    private BigDecimal singleCostPrice;

    private Integer combineStock;
}
