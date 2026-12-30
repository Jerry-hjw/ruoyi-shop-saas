package com.ruoyi.shop.model.api.response.body.product;

import com.ruoyi.model.api.v1.response.body.ResponseBody;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@ApiModel
@Data
public class GetProductCategoryModel extends ResponseBody {

    @ApiModelProperty(value = "分类的ID",example = "146")
    private Long id;

    @ApiModelProperty(value = "名称",example = "红酒")
    private String name;

    @ApiModelProperty(value = "分类图片",example = "")
    private String icon;

}
