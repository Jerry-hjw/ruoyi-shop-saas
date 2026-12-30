package com.ruoyi.shop.model.api.request.body;

import com.ruoyi.model.api.v1.request.body.RequestBody;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class GetAdListRequestBody extends RequestBody {

    @ApiModelProperty(value = "图片位置")
    private String position;

}
