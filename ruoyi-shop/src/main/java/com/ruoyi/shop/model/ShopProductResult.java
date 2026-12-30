package com.ruoyi.shop.model;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 查询单个产品进行修改时返回的结果
 * Created by macro on 2018/4/26.
 */
@Data
public class ShopProductResult extends ShopProductModel {

    private Long cateParentId;

    private BigDecimal unitCostPrice;

    private BigDecimal maxInPrice;
}
