package com.ruoyi.shop.model;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class ShopOrderReportModel {
    //订单编号
    private String orderSn;

    //订单来源
    private String orderSource;

    //支付方式
    private String payType;

    //交易类型
    private String transactionType;

    //订单状态
    private String orderStatus;

    //商品总金额
    private BigDecimal totalAmount;

    //优惠券金额
    private BigDecimal discountedPrice;

    //积分抵扣
    private BigDecimal pointsDeduction;

    //实收金额
    private BigDecimal actualAmount;

    //退款金额
    private BigDecimal refundAmount;

    //订单时间
    private String orderTimeStr;

    //商品编号
    private String productCode;

    //商品名称
    private String productName;

    //销售数量
    private Integer salesVolume;

    //商品单价
    private BigDecimal productPrice;

    //会员等级折扣金额
    private BigDecimal discountAmount;

    //会员手机号
    private String memberPhone;

}
