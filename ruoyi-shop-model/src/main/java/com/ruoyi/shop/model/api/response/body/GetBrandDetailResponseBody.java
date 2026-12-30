package com.ruoyi.shop.model.api.response.body;

import com.ruoyi.model.api.v1.response.body.ResponseBody;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel
public class GetBrandDetailResponseBody extends ResponseBody {

    @ApiModelProperty(value = "品牌ID", example = "1")
    private Long id;

    @ApiModelProperty(value = "品牌LOGO", example = "1")
    private String logo;

    @ApiModelProperty(value = "品牌图片", example = "1")
    private String pic;

    @ApiModelProperty(value = "PC品牌图片", example = "1")
    private String pcPic;

    @ApiModelProperty(value = "品牌名称", example = "1")
    private String name;

    @ApiModelProperty(value = "品牌商品数量", example = "100")
    private Long productCount;

}
