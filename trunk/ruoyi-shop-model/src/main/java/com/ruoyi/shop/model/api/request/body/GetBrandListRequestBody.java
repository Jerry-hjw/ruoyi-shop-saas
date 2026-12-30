package com.ruoyi.shop.model.api.request.body;

import com.ruoyi.model.api.v1.request.body.RequestBody;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@ApiModel
@Data
public class GetBrandListRequestBody extends RequestBody {

    @ApiModelProperty(value = "每页记录", required = true, example = "8")
    private Integer pageSize;

    @ApiModelProperty(value = "当前页数", required = true, example = "1")
    private Integer currentPage;

    @ApiModelProperty(value = "首字母", required = true)
    private String firstLetter;

    @ApiModelProperty(value = "品牌名称", required = true)
    private String brandName;

}
