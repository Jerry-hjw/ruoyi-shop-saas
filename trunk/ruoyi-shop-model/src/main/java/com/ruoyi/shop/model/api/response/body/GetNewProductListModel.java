package com.ruoyi.shop.model.api.response.body;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

@Data
@ApiModel
public class GetNewProductListModel {

    @ApiModelProperty(value = "图片",example = "http://__REDACTED_HOST__/mall/images/20180615/5ad83a4fN6ff67ecd.jpg!cc_350x449.jpg")
    private String pic;

    @ApiModelProperty(value = "名称",example = "HLA海澜之家简约动物印花短袖T恤")
    private String name;

    @ApiModelProperty(value = "副标题",example = "2018夏季新品微弹舒适新款短T男生 6月6日-6月20日，满300减30，参与互动赢百元礼券，立即分享赢大奖")
    private String subTitle;

    @ApiModelProperty(value = "价格",example = "98.00")
    private BigDecimal price;

    @ApiModelProperty(value = "零售价",example = "98.00")
    private BigDecimal originalPrice;

    @ApiModelProperty(value = "仓库类型",example = "1")
    private Integer warehouseType;

    @ApiModelProperty(value = "商品ID",example = "1")
    private Long id;

    @ApiModelProperty(value = "库存数",example = "1")
    private Long stockQuantity;

    @ApiModelProperty(value = "是否是收藏商品", example = "0")
    private Integer isCollection;

}
