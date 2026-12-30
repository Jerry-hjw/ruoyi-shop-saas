package com.ruoyi.shop.model;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class TakeDeliveryRecordModel {

    private Long id;

    private String orderSn;

    private String idName;

    private String expectDeliveryTime;

    private String payType;

    private String pickUpPhone;

    private String pickUpPoint;

    private BigDecimal total;

    private Integer totalCount;

    private BigDecimal totalForMop;

    private String pickUpSn;

    private List<TakeDeliveryProductModel> products;

    private String takeTypeName;

    private String memberName;

    private String memberPhone;
}
