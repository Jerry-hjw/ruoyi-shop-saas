package com.ruoyi.shop.model.api.response.body.product;

import io.swagger.annotations.ApiModelProperty;

import java.util.List;

public class GetProductDetailSkuListModel {

    @ApiModelProperty(value = "商品类型id",example = "1")
    private Long skuId;

    @ApiModelProperty(value = "商品类型名称",example = "颜色")
    private String name;

    @ApiModelProperty(value = "商品类型名称",example = "颜色")
    private List<GetProductDetailAttrValueModel> getProductDetailAttrValueModelList;

}
