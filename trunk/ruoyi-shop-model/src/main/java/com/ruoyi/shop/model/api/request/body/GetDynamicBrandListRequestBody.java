package com.ruoyi.shop.model.api.request.body;

import com.ruoyi.model.api.v1.request.body.RequestBody;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@ApiModel
@Data
public class GetDynamicBrandListRequestBody extends RequestBody {

    @ApiModelProperty(value = "关键字")
    private String keywords;

    @ApiModelProperty(value = "Category ID")
    private Long[] categoryId;

}
