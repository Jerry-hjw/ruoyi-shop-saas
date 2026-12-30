package com.ruoyi.shop.model.api.response.body.takeDelivery;

import io.swagger.annotations.ApiModelProperty;

import java.math.BigDecimal;

public class PickUpRecordModel {
    @ApiModelProperty(value = "提货记录id", example = "12")
    private Long id;

    @ApiModelProperty(value = "订单id", example = "100")
    private Long orderId;

    @ApiModelProperty(value = "订单编号", example = "100")
    private String orderSn;

    @ApiModelProperty(value = "提货时间", example = "2021-05-26 14:22:12")
    private String pickUpTime;

    @ApiModelProperty(value = "货物数量", example = "2")
    private Integer count;

    @ApiModelProperty(value = "货物价格", example = "6888.00")
    private BigDecimal amount;

    @ApiModelProperty(value = "核销状态", example = "0")
    private Integer takeType;

    @ApiModelProperty(value = "提货编号")
    private String pickUpSn;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getOrderId() {
        return orderId;
    }

    public void setOrderId(Long orderId) {
        this.orderId = orderId;
    }

    public String getPickUpTime() {
        return pickUpTime;
    }

    public void setPickUpTime(String pickUpTime) {
        this.pickUpTime = pickUpTime;
    }

    public Integer getCount() {
        return count;
    }

    public void setCount(Integer count) {
        this.count = count;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getOrderSn() {
        return orderSn;
    }

    public void setOrderSn(String orderSn) {
        this.orderSn = orderSn;
    }

    public Integer getTakeType() {
        return takeType;
    }

    public void setTakeType(Integer takeType) {
        this.takeType = takeType;
    }

    public String getPickUpSn() {
        return pickUpSn;
    }

    public void setPickUpSn(String pickUpSn) {
        this.pickUpSn = pickUpSn;
    }
}
