package com.ruoyi.shop.model.api.response.body.product;

import io.swagger.annotations.ApiModelProperty;

import java.util.List;

public class GetProductDetailAttrModel {

    @ApiModelProperty(value = "商品类型id",example = "1")
    private Long productAttributeId;

    @ApiModelProperty(value = "商品类型名称",example = "颜色")
    private String name;

    @ApiModelProperty(value = "商品类型名称",example = "颜色")
    private List<GetProductDetailAttrValueModel> getProductDetailAttrValueModelList;

    public Long getProductAttributeId() {
        return productAttributeId;
    }

    public void setProductAttributeId(Long productAttributeId) {
        this.productAttributeId = productAttributeId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public List<GetProductDetailAttrValueModel> getGetProductDetailAttrValueModelList() {
        return getProductDetailAttrValueModelList;
    }

    public void setGetProductDetailAttrValueModelList(List<GetProductDetailAttrValueModel> getProductDetailAttrValueModelList) {
        this.getProductDetailAttrValueModelList = getProductDetailAttrValueModelList;
    }
}
