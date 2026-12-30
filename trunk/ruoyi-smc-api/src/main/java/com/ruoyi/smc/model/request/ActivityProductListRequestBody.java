package com.ruoyi.smc.model.request;

import com.ruoyi.model.api.v1.request.body.RequestBody;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class ActivityProductListRequestBody extends RequestBody {

    @ApiModelProperty(value = "活动ID", example = "10", required = true)
    private Long activityId;

    @ApiModelProperty(value = "每页数量", example = "10", required = true)
    private Integer pageSize;

    @ApiModelProperty(value = "当前页码", example = "1", required = true)
    private Integer currentPage;
}
