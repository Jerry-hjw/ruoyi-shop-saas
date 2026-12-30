package com.ruoyi.smc.model;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class SmcBrandListModel {

    @ApiModelProperty(value = "品牌ID", example = "1")
    private Long brandId;

    @ApiModelProperty(value = "品牌名", example = "1")
    private String brandName;


}
