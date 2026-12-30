package com.ruoyi.shop.model.api.response.body.product;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

@ApiModel
@Data
public class GetProductCollectionListModel {

    @ApiModelProperty(value = "id", example = "1")
    private Long id;

    @ApiModelProperty(value = "类型（0普通、1精选活动、2秒杀活动）", example = "0")
    private Integer type;

    @ApiModelProperty(value = "商品价格", example = "100000")
    private BigDecimal price;

    @ApiModelProperty(value = "商品图片", example = "URL")
    private String productPic;

    @ApiModelProperty(value = "商品名称", example = "RTX 3090")
    private String productName;

    @ApiModelProperty(value = "商品是否已下架", example = "true")
    private boolean isObtained;

    @ApiModelProperty(value = "商品规格", example = "公版，12G")
    private String productAttr;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Integer getType() {
        return type;
    }

    public void setType(Integer type) {
        this.type = type;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public String getProductPic() {
        return productPic;
    }

    public void setProductPic(String productPic) {
        this.productPic = productPic;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public boolean isObtained() {
        return isObtained;
    }

    public void setObtained(boolean obtained) {
        isObtained = obtained;
    }

    public String getProductAttr() {
        return productAttr;
    }

    public void setProductAttr(String productAttr) {
        this.productAttr = productAttr;
    }
}
