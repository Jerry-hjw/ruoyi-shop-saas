package com.ruoyi.shop.model;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class OfflineSalesModel {

    private Long id;

    private String orderSn;

    private String createTime;

    private String payType;

    private BigDecimal totalAmountForHkd;

    private BigDecimal totalAmountForMop;

    private List<OfflineSalesProductModel> products;

    private String memberName;

    private String memberPhone;

    //金额币种
    private String amountCurrency;

    /**
     * 发货单编号
     */
    private Long deliveryId;

    private String receiveAddress;

    private String receiverName;

    private String receiverPhone;

    private String remark;

    private String shippingWay;

}
