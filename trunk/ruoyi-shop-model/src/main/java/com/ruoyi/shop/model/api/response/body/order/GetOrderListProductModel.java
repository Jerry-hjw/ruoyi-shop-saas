package com.ruoyi.shop.model.api.response.body.order;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

@ApiModel
@Data
public class GetOrderListProductModel {

    @ApiModelProperty(value = "购买数量",example = "1")
    private Long count;

    @ApiModelProperty(value = "商品价格",example = "8848.00")
    private BigDecimal price;

    @ApiModelProperty(value = "商品名称",example = "8848钛合金手机")
    private String name;

    @ApiModelProperty(value = "商品图片",example = "http://__REDACTED_HOST__/mall/images/20180607/5ac1bf58Ndefaac16.jpg")
    private String pic;

    @ApiModelProperty(value = "商品规格",example = "98.00")
    private String spData;

    private String spDataFormat;

    @ApiModelProperty(value = "商品id")
    private Long productId;

    private Long shopPortionReturnProductId;

    @ApiModelProperty(value = "退款数量",example = "1")
    private Long refundCount;

    @ApiModelProperty(value = "商品类型(0:普通商品；1:精选活动；2:秒杀商品)")
    private Integer activityType;

    @ApiModelProperty(value = "精选活动商品id")
    private Long activityProductId;

    @ApiModelProperty(value = "秒杀商品id")
    private Long seckillProductId;

    @ApiModelProperty(value = "佣金", example = "66.00")
    private BigDecimal commission;

    public Long getCount() {
        return count;
    }

    public void setCount(Long count) {
        this.count = count;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPic() {
        return pic;
    }

    public void setPic(String pic) {
        this.pic = pic;
    }

    public String getSpData() {
        return spData;
    }

    public void setSpData(String spData) {
        this.spData = spData;
    }
}
