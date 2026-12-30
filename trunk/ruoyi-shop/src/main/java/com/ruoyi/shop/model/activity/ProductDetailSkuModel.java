package com.ruoyi.shop.model.activity;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
@Data
public class ProductDetailSkuModel {

    @ApiModelProperty(value = "skuId",example = "1")
    private Long skuId;

    @ApiModelProperty(value = "商品价格",example = "1")
    private BigDecimal price;

    @ApiModelProperty(value = "商品库存",example = "1")
    private Long stockNum;

    @ApiModelProperty(value = "商品规格值")
    private String spdata;

    @ApiModelProperty(value = "图片")
    private String pic;

}
