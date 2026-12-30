package com.ruoyi.smc.model;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
public class SmcCategoryListModel {
    @ApiModelProperty(value = "分类ID", example = "1")
    private Long categoryId;

    @ApiModelProperty(value = "父分类ID", example = "1")
    private Long parentId;

    @ApiModelProperty(value = "分类名", example = "1")
    private String categoryName;

    @ApiModelProperty(value = "子分类列表", example = "1")
    private List<SmcCategoryListModel> subList;
}
