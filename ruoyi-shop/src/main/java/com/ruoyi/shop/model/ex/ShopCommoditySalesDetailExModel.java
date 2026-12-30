package com.ruoyi.shop.model.ex;

import cn.afterturn.easypoi.excel.annotation.Excel;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

@Data
public class ShopCommoditySalesDetailExModel implements Serializable {
    @Excel(name = "訂單編號", orderNum = "1", width = 18)
    private String orderSn;

    /** $column.columnComment */
    @Excel(name = "商品分类",  orderNum = "2", width = 11)
    private String productCategoryName;

    @Excel(name = "商品名称", orderNum = "5", width = 40)
    private String productName;

    @Excel(name = "規格", orderNum = "6", width = 20)
    private String productSku;

    @Excel(name = "單位", orderNum = "7")
    private String unitName;

    /**
     * 货号(shop_product.product_sn)
     */
    @Excel(name = "商品編碼", orderNum = "3", width = 18)
    private String productSn;

    /** 会员价 */
    @Excel(name = "銷售金額", orderNum = "9", width = 14)
    private BigDecimal productPrice;

    /**
     * 酒微仓公仓编号
     */
    @Excel(name = "酒微仓公仓编号", orderNum = "4", width = 20)
    private String productCode;

    @Excel(name = "商品數量", orderNum = "8")
    private Integer productQuantity;

    @Excel(name = "进货价", orderNum = "10", width = 14)
    private BigDecimal inPrice;

    @Excel(name = "平均成本价", orderNum = "11", width = 14)
    private BigDecimal averagePrice;
}
