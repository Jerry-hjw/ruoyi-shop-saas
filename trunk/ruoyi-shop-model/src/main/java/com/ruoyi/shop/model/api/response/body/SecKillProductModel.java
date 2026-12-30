package com.ruoyi.shop.model.api.response.body;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

@ApiModel
@Data
public class SecKillProductModel {

    @ApiModelProperty(value = "秒杀活动商品ID", example = "26")
    private Long id;

    @ApiModelProperty(value = "秒杀活动商品名称", example = "华为 HUAWEI P20 ")
    private String name;

    @ApiModelProperty(value = "活动价格", example = "3999.00")
    private BigDecimal price;

    @ApiModelProperty(value = "零售价", example = "98.00")
    private BigDecimal originalPrice;

    @ApiModelProperty(value = "活动商品图片", example = "http://__REDACTED_HOST__/mall/images/20180615/5ad83a4fN6ff67ecd.jpg!cc_350x449.jpg")
    private String pic;

    @ApiModelProperty(value = "仓库类型", example = "1")
    private Integer warehouseType;

    @ApiModelProperty(value = "总分配库存", example = "100")
    private Long totalStock;

    @ApiModelProperty(value = "剩余库存", example = "50")
    private Long stock;

    @ApiModelProperty(value = "是否是收藏品", example = "0")
    private Integer isCollection;

}
