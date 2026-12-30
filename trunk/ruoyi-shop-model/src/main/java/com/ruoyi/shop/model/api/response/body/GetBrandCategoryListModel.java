package com.ruoyi.shop.model.api.response.body;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@ApiModel
@Data
public class GetBrandCategoryListModel {

    @ApiModelProperty(value = "一级分类的ID",example = "146")
    private Long id;

    @ApiModelProperty(value = "名称",example = "红酒")
    private String name;
}
