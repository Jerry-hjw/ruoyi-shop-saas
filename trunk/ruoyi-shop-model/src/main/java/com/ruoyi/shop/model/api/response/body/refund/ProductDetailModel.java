package com.ruoyi.shop.model.api.response.body.refund;

import io.swagger.annotations.ApiModelProperty;

import java.math.BigDecimal;

public class ProductDetailModel {
    @ApiModelProperty(value = "商品ID")
    private Long id;

    @ApiModelProperty(value = "商品名称")
    private String name;

    @ApiModelProperty(value = "商品价格")
    private BigDecimal price;

    @ApiModelProperty(value = "商品图片")
    private String pic;

    @ApiModelProperty(value = "商品规格")
    private String productAttr;

    @ApiModelProperty(value = "数量")
    private Integer count;

    @ApiModelProperty(value = "校验数量")
    private Integer checkCount;

    @ApiModelProperty(value = "可退货数量")
    private Integer canReturnCount;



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

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public String getPic() {
        return pic;
    }

    public void setPic(String pic) {
        this.pic = pic;
    }

    public String getProductAttr() {
        return productAttr;
    }

    public void setProductAttr(String productAttr) {
        this.productAttr = productAttr;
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

    public Integer getCanReturnCount() {
        return canReturnCount;
    }

    public void setCanReturnCount(Integer canReturnCount) {
        this.canReturnCount = canReturnCount;
    }
}
