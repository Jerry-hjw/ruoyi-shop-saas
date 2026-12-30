package com.ruoyi.shop.model;

import lombok.Data;

import java.util.Date;

@Data
public class WarehouseDeliveryReportModel {

    private Long deliveryQueryId;

    private Long deliveryId;//发货单编号

    private String orderSn;//订单编号

    private String receiverPhone;//手机号

    private String deliverySn;//快递单号

    private String deliveryCompany;//快递公司

    private Date createTime;

    private Date createTimeEnd;

    private Integer status;//发货状态

    private Integer warehouseType; //商品仓库类型

    private Long orderId;//订单ID

    private Long warehouseId;//仓库ID

    private Long warehouseSubId;//子仓库ID

}
