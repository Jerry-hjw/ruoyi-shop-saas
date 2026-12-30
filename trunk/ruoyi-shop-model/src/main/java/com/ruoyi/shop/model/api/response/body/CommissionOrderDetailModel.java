package com.ruoyi.shop.model.api.response.body;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class CommissionOrderDetailModel {

    private String orderSn;

    private Integer status;

    private String createTime;

    private BigDecimal distributorProfit;

    private BigDecimal actualRefund;
    //0没有退款 1退款
    private Integer returnStatus = 0;

    private Integer settlementStatus;

}
