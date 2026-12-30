package com.ruoyi.pos.model;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
public class PosCombinProductModel {

    @ApiModelProperty(value = "商品ID")
    private Long productId;

    @ApiModelProperty(value = "仓库商品列表")
    private List<PosCombinProductRfidModel> posCombinProductRfidModelList;

}
