package com.ruoyi.shop.model.api.response.body.product;

import io.swagger.annotations.ApiModelProperty;

public class GetProductDetailAttrValueModel {

    @ApiModelProperty(value = "商品规格id",example = "1")
    private Long productAttributeValueId;

    @ApiModelProperty(value = "商品规格名称",example = "黄色")
    private String value;

    public Long getProductAttributeValueId() {
        return productAttributeValueId;
    }

    public void setProductAttributeValueId(Long productAttributeValueId) {
        this.productAttributeValueId = productAttributeValueId;
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }
}
