package com.ruoyi.shop.model.api.request.body;

import com.ruoyi.model.api.v1.request.body.RequestBody;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@ApiModel
@Data
public class GetActivityListRequestBody extends RequestBody {

    @ApiModelProperty(value = "每页数量",example = "6")
    private Integer pageSize;

    @ApiModelProperty(value = "当前页面",example = "1")
    private Integer currentPage;
}
