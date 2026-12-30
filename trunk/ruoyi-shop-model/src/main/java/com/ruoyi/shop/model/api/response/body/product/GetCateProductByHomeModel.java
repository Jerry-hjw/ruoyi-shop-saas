package com.ruoyi.shop.model.api.response.body.product;

import com.ruoyi.model.api.v1.response.body.ResponseBody;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@ApiModel
@Data
public class GetCateProductByHomeModel extends ResponseBody {

    @ApiModelProperty(value = "分类的ID", example = "146")
    private Long id;

    @ApiModelProperty(value = "名称", example = "红酒")
    private String name;

    @ApiModelProperty(value = "分类图片", example = "")
    private String icon;

    @ApiModelProperty(value = "PC分类图片", example = "")
    private String pcIcon;

    @ApiModelProperty(value = "商品列表")
    private List<GetProductModel> productModelList;

}
