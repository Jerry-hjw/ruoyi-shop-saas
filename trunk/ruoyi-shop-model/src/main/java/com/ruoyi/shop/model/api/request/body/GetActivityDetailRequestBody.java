package com.ruoyi.shop.model.api.request.body;

import com.ruoyi.model.api.v1.request.body.RequestBody;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@ApiModel
@Data
public class GetActivityDetailRequestBody extends RequestBody {

    @ApiModelProperty(value = "精选活动ID",example = "7")
    private Long id;

}
