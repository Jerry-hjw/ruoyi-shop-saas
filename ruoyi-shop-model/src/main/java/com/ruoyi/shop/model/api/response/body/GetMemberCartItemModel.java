package com.ruoyi.shop.model.api.response.body;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

@ApiModel
@Data
public class GetMemberCartItemModel {

    @ApiModelProperty(value = "购物车id",example = "1")
    private Long id;

    @ApiModelProperty(value = "商品id",example = "1")
    private Long productId;

    @ApiModelProperty(value = "购买数量",example = "2")
    private Long quantity;

    @ApiModelProperty(value = "添加到购物车的价格",example = "8848.00")
    private BigDecimal price;

    @ApiModelProperty(value = "商品图片",example = "1")
    private String productPic;

    @ApiModelProperty(value = "商品名称",example = "8848钛合金手机")
    private String productName;

    @ApiModelProperty(value = "是否已过期",example = "1")
    private Integer status;

    @ApiModelProperty(value = "商品规格",example = "金色")
    private String productAttr;

    @ApiModelProperty(value = "活动类型",example = "0")
    private Integer activityType;

    @ApiModelProperty(value = "精选活动商品ID",example = "0")
    private Long activityProductId;

    @ApiModelProperty(value = "秒杀活动商品ID",example = "0")
    private Long seckillProductId;

    @ApiModelProperty(value = "商品库存",example = "0")
    private Long stockQuantity;

    @ApiModelProperty(value = "是否是收藏品", example = "0")
    private Integer isCollection;

}
