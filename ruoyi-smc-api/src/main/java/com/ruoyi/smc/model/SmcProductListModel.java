package com.ruoyi.smc.model;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class SmcProductListModel {
    @ApiModelProperty(value = "记录ID",example = "活动、秒杀")
    private Long id;

    @ApiModelProperty(value = "商品ID",example = "1")
    private Long productId;

    @ApiModelProperty(value = "图片")
    private String pic;

    @ApiModelProperty(value = "名称",example = "HLA海澜之家简约动物印花短袖T恤")
    private String name;

    @ApiModelProperty(value = "副标题")
    private String subTitle;

    @ApiModelProperty(value = "会员价格",example = "98.00")
    private BigDecimal price;

    @ApiModelProperty(value = "原价")
    private BigDecimal originalPrice;

    @ApiModelProperty(value = "加盟价")
    private BigDecimal franchiseePrice;

    @ApiModelProperty(value = "仓库类型",example = "0-保税仓 1-国内仓 2-国外仓")
    private Integer warehouseType;

    @ApiModelProperty(value = "库存数",example = "1")
    private Long stockQuantity;

    @ApiModelProperty(value = "佣金", example = "10.00")
    private BigDecimal commissionPrice;

    @ApiModelProperty(value = "是否为珍藏品",example = "0-是 1-不是")
    private Integer isCollection;

    @ApiModelProperty(value = "销量",example = "0")
    private Integer sale;

    @ApiModelProperty(value = "单位",example = "0")
    private String unit;

    @ApiModelProperty(value = "复合商品单位数量",example = "0")
    private Integer combinStock;

}
