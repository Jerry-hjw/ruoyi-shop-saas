package com.ruoyi.shop.model.api.response.body;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

@ApiModel
@Data
public class ActivityProductModel {

    @ApiModelProperty(value = "精选活动商品ID", example = "26")
    private Long id;

    @ApiModelProperty(value = "活动商品名称", example = "华为 HUAWEI P20 ")
    private String name;

    @ApiModelProperty(value = "副标题", example = "2018夏季新品微弹舒适新款短T男生 6月6日-6月20日，满300减30，参与互动赢百元礼券，立即分享赢大奖")
    private String subTitle;

    @ApiModelProperty(value = "多规格商品默认展示价", example = "300.00")
    private BigDecimal skuShowPrice;

    @ApiModelProperty(value = "活动价格", example = "3999.00")
    private BigDecimal price;

    @ApiModelProperty(value = "零售价", example = "98.00")
    private BigDecimal originalPrice;

    @ApiModelProperty(value = "活动商品图片", example = "http://__REDACTED_HOST__/mall/images/20180615/5ad83a4fN6ff67ecd.jpg!cc_350x449.jpg")
    private String pic;

    @ApiModelProperty(value = "仓库类型", example = "1")
    private Integer warehouseType;

    @ApiModelProperty(value = "商品库存",example = "1")
    private Long stockQuantity;

    @ApiModelProperty(value = "是否是收藏品", example = "0")
    private Integer isCollection;

}
