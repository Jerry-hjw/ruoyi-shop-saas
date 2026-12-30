package com.ruoyi.shop.model.api.response.body.refund;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

@ApiModel
@Data
public class OrderRefundProductModel {

    @ApiModelProperty(value = "退货数量", example = "2")
    private Long refundCount;

    @ApiModelProperty(value = "商品名称", example = "华为5A")
    private String productName;

    @ApiModelProperty(value = "商品图片", example = "http://__REDACTED_HOST__/mall/images/20180607/5ac1bf58Ndefaac16.jpg")
    private String productPic;

    @ApiModelProperty(value = "商品价格", example = "18888.00")
    private BigDecimal productPrice;

    @ApiModelProperty(value = "商品规格", example = "金色")
    private String productAttr;

}
