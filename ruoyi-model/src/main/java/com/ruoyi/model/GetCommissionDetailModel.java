package com.ruoyi.model;

import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

@Data
public class GetCommissionDetailModel {

    private Integer status;

    private String orderSn;

    private Date orderTime;

    private Date commissionTime;

    private BigDecimal payAmount;

    private BigDecimal commissionAmount;

    private String receiverName;

    private String receiverPhone;

    private Integer refundType;

    private BigDecimal refundSaleAmount;

}
