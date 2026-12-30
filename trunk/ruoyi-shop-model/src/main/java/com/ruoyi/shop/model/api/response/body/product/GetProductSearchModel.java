package com.ruoyi.shop.model.api.response.body.product;

import com.ruoyi.model.api.v1.response.body.ResponseBody;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * PrivacyPolicyResponseBody
 *
 * @author ruoyi
 */
@Data
public class GetProductSearchModel {

    @ApiModelProperty(value = "商品ID")
    private Long id;

    @ApiModelProperty(value = "商品名称")
    private String name;

    @ApiModelProperty(value = "商品价格")
    private BigDecimal price;

    @ApiModelProperty(value = "商品价格")
    private Long stock;

    @ApiModelProperty(value = "商品图片")
    private String pic;

    @ApiModelProperty(value = "仓库类型")
    private Integer warehouseType;

}
