package com.ruoyi.smc.model;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class SmcAdvertisementModel {

    @ApiModelProperty(value = "商城广告的ID", example = "1")
    private Long id;

    @ApiModelProperty(value = "标题", example = "广告一")
    private String name;

    @ApiModelProperty(value = "广告首页图片地址", example = "/profile/2021/03/01/0c923663-818a-464d-8afd-b13ed138d061.jpg")
    private String picture;

    @ApiModelProperty(value = "广告首页类型", example = "0-链接 1-品牌分类 2-商品分类")
    private String type;

    @ApiModelProperty(value = "广告类型内容", example = "0")
    private String typeContent;
}
