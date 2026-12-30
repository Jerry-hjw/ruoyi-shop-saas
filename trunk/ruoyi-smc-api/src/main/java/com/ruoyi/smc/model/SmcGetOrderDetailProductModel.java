package com.ruoyi.smc.model;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class SmcGetOrderDetailProductModel {

    private Long productId;

    private String productPic;

    private String productName;

    private BigDecimal productPrice;

    private Integer productQuantity;

    //------------------------------------------------------
    /**分销方式（0：固定金额返佣:，1：按比例分成返佣）
     *
     */
//    private Integer promotionType;

    //一级
    private BigDecimal distributorProfit;

    //二级
    private BigDecimal secondDistributorProfit;

}
