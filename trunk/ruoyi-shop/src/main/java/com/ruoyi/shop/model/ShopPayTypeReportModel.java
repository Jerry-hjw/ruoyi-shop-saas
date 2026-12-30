package com.ruoyi.shop.model;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class ShopPayTypeReportModel {
    //支付方式
    private String payTypeName;

    //支付方式
    private Integer payType;

    //总金额
    private BigDecimal totalAmount;

    //总金额
    private String totalAmountStr;

    /**
     * mop支付金额
     */
    private String mopPrice;

    /**
     * hkd支付金额
     */
    private String hkdPrice;

    private Long salespointId;
}
