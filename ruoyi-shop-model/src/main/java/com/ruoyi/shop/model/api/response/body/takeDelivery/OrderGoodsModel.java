package com.ruoyi.shop.model.api.response.body.takeDelivery;

import io.swagger.annotations.ApiModelProperty;

import java.math.BigDecimal;

public class OrderGoodsModel {
    @ApiModelProperty(value = "商品id", example = "10")
    private Long id;

    @ApiModelProperty(value = "商品名称", example = "拉菲")
    private String name;

    @ApiModelProperty(value = "商品规格Id", example = "6")
    private Long productSkuId;

    @ApiModelProperty(value = "商品规格", example = "500ml")
    private String productAttr;

    @ApiModelProperty(value = "商品图片", example = "http://__REDACTED_HOST__/mall/images/20180607/5ac1bf58Ndefaac16.jpg")
    private String pic;

    @ApiModelProperty(value = "商品价格", example = "88888.00")
    private BigDecimal price;

    @ApiModelProperty(value = "购买数量", example = "5")
    private Integer count;

    @ApiModelProperty(value = "校验数量", example = "2")
    private Integer checkCount;

    @ApiModelProperty(value = "是否选择")
    private boolean isCheck;

    @ApiModelProperty(value = "订单商品id")
    private Long orderItemId;

    @ApiModelProperty(value = "提货单明细id")
    private Long takeDeliveryItemId;

    public Long getTakeDeliveryItemId() {
        return takeDeliveryItemId;
    }

    public void setTakeDeliveryItemId(Long takeDeliveryItemId) {
        this.takeDeliveryItemId = takeDeliveryItemId;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getProductAttr() {
        return productAttr;
    }

    public void setProductAttr(String productAttr) {
        this.productAttr = productAttr;
    }

    public String getPic() {
        return pic;
    }

    public void setPic(String pic) {
        this.pic = pic;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public Integer getCount() {
        return count;
    }

    public void setCount(Integer count) {
        this.count = count;
    }

    public Integer getCheckCount() {
        return checkCount;
    }

    public void setCheckCount(Integer checkCount) {
        this.checkCount = checkCount;
    }

    public boolean isCheck() {
        return isCheck;
    }

    public void setCheck(boolean check) {
        isCheck = check;
    }

    public Long getOrderItemId() {
        return orderItemId;
    }

    public void setOrderItemId(Long orderItemId) {
        this.orderItemId = orderItemId;
    }

    public Long getProductSkuId() {
        return productSkuId;
    }

    public void setProductSkuId(Long productSkuId) {
        this.productSkuId = productSkuId;
    }
}
