package com.ruoyi.smc.model;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class SmcOrderDetailProductModel {

    @ApiModelProperty(value = "商品id")
    private Long productId;

    @ApiModelProperty(value = "商品名称",example = "8848钛合金手机")
    private String name;

    @ApiModelProperty(value = "商品价格",example = "8848.00")
    private BigDecimal price;

    @ApiModelProperty(value = "商品图片")
    private String pic;

    @ApiModelProperty(value = "商品价格",example = "0：固定金额返佣:，1：按比例分成返佣")
    private Integer promotionType;

    @ApiModelProperty(value = "购买数量",example = "1")
    private Integer productQuantity;

    @ApiModelProperty(value = "佣金")
    private BigDecimal commissionPrice;
}
